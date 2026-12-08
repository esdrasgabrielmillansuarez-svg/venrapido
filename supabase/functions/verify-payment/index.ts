import { createClient } from 'npm:@supabase/supabase-js@2';

const json = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json' } });

/**
 * Contrato neutral del proveedor. Cambiar `veripay` por otro PSP venezolano
 * (VEX Pay, Pabilo, ViPPO, Cachicamo) no requiere cambios en la app Flutter.
 */
interface ProviderResult {
  state: 'verified' | 'review' | 'notFound' | 'failed';
  providerReference: string | null;
  signatureValid: boolean;
  message: string;
}

async function verifyHmac(raw: string, signature: string, secret: string): Promise<boolean> {
  const key = await crypto.subtle.importKey(
    'raw', new TextEncoder().encode(secret),
    { name: 'HMAC', hash: 'SHA-256' }, false, ['verify'],
  );
  const bytes = Uint8Array.from(signature.match(/.{2}/g) ?? [], (b) => parseInt(b, 16));
  return crypto.subtle.verify('HMAC', key, bytes, new TextEncoder().encode(raw));
}

async function verifyWithProvider(reference: string, amount: number): Promise<ProviderResult> {
  const provider = Deno.env.get('PAYMENT_PROVIDER') ?? 'mock';

  if (provider === 'veripay') {
    // TODO: confirmar con veripay.lat el endpoint real. Su sitio publico solo
    // documenta API de integracion directa a ERP en el plan Enterprise.
    const endpoint = Deno.env.get('VERIPAY_VERIFY_URL');
    const key = Deno.env.get('VERIPAY_API_KEY');
    if (!endpoint || !key) return {
      state: 'failed', providerReference: null, signatureValid: false,
      message: 'Veripay no configurado (Enterprise)',
    };
    const res = await fetch(endpoint, {
      method: 'POST',
      headers: { 'content-type': 'application/json', 'x-api-key': key },
      body: JSON.stringify({ reference, amount }),
    });
    if (!res.ok) return {
      state: 'failed', providerReference: null, signatureValid: false,
      message: `Proveedor respondio ${res.status}`,
    };
    const data = await res.json();
    return {
      state: data.verificado ? 'verified' : 'notFound',
      providerReference: data.id ?? null,
      signatureValid: true,
      message: data.verificado ? 'Conciliado por el proveedor' : 'Movimiento no encontrado',
    };
  }

  // Mock de desarrollo: referencia de 8 digitos y monto positivo.
  await new Promise((r) => setTimeout(r, 400));
  const ok = /^\d{8}$/.test(reference) && amount > 0;
  return {
    state: ok ? 'verified' : 'notFound',
    providerReference: ok ? `vp_${reference}` : null,
    signatureValid: ok,
    message: ok ? 'Pago conciliado contra movimiento bancario' : 'Referencia invalida',
  };
}

Deno.serve(async (req) => {
  const supabase = createClient(
    Deno.env.get('SUPABASE_URL')!,
    Deno.env.get('SUPABASE_SERVICE_ROLE_KEY')!,
  );

  // A) Webhook firmado del proveedor: fuente de verdad.
  const url = new URL(req.url);
  if (url.pathname.endsWith('/webhook') && req.method === 'POST') {
    const raw = await req.text();
    const signature = req.headers.get('x-provider-signature') ?? '';
    const secret = Deno.env.get('PAYMENT_WEBHOOK_SECRET') ?? '';
    if (!secret || !(await verifyHmac(raw, signature, secret))) {
      return json({ error: 'invalid signature' }, 401);
    }
    const event = JSON.parse(raw);
    // Idempotencia: upsert por (ride_id, reference).
    await supabase.from('payments').upsert({
      ride_id: event.rideId,
      reference: event.reference,
      provider: Deno.env.get('PAYMENT_PROVIDER') ?? 'mock',
      provider_reference: event.providerReference,
      amount_ves: event.amount,
      amount_usd: event.amountUsd ?? null,
      status: event.verified ? 'verified' : 'review',
      signature_valid: true,
      raw: event,
    }, { onConflict: 'ride_id,reference' });
    if (event.verified) {
      await supabase.from('rides').update({ status: 'completed' }).eq('id', event.rideId);
    }
    return json({ received: true });
  }

  // B) Verificacion solicitada por la app (UX inmediata; el webhook manda).
  if (req.method !== 'POST') return json({ error: 'method not allowed' }, 405);
  const { rideId, reference, amount, amountUsd, idempotencyKey } = await req.json();
  if (!rideId || !reference || !amount) return json({ error: 'missing fields' }, 400);

  const result = await verifyWithProvider(String(reference), Number(amount));
  await supabase.from('payments').upsert({
    ride_id: rideId,
    reference: String(reference),
    provider: Deno.env.get('PAYMENT_PROVIDER') ?? 'mock',
    provider_reference: result.providerReference,
    amount_ves: Number(amount),
    amount_usd: amountUsd == null ? null : Number(amountUsd),
    status: result.state === 'verified' ? 'verified' : 'pending',
    signature_valid: result.signatureValid,
    raw: { idempotencyKey, ...result },
  }, { onConflict: 'ride_id,reference' });

  return json(result);
});
