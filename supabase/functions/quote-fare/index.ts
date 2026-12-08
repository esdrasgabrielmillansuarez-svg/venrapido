const json = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json' } });

Deno.serve(async (req) => {
  if (req.method !== 'POST') return json({ error: 'method not allowed' }, 405);

  const { origin, destination } = await req.json();
  if (!origin || !destination) return json({ error: 'origin and destination required' }, 400);

  const key = Deno.env.get('GOOGLE_MAPS_KEY');
  if (!key) return json({ error: 'GOOGLE_MAPS_KEY not configured' }, 500);

  const response = await fetch('https://routes.googleapis.com/directions/v2:computeRoutes', {
    method: 'POST',
    headers: {
      'content-type': 'application/json',
      'X-Goog-Api-Key': key,
      // FieldMask evita cobrar campos innecesarios (categoría Essentials).
      'X-Goog-FieldMask': 'routes.distanceMeters,routes.duration',
    },
    body: JSON.stringify({
      origin: { location: { latLng: { latitude: origin.lat, longitude: origin.lng } } },
      destination: { location: { latLng: { latitude: destination.lat, longitude: destination.lng } } },
      travelMode: 'DRIVE',
      routingPreference: 'TRAFFIC_AWARE',
    }),
  });

  if (!response.ok) return json({ error: 'Routes API failed', detail: await response.text() }, 502);
  const data = await response.json();
  const route = data.routes?.[0];
  if (!route) return json({ error: 'no route found' }, 404);

  const distanceKm = Number(route.distanceMeters) / 1000;
  const durationMin = Math.max(1, Math.round(parseInt(route.duration ?? '0s') / 60));
  const rateVes = Number(Deno.env.get('BCV_RATE_VES') ?? '0');
  if (!(rateVes > 0)) return json({ error: 'BCV_RATE_VES not configured' }, 500);

  // Misma regla que la app: mínimo fijo hasta 5 km y US$ 0,20 por km iniciado de más.
  // Se calcula en centavos para evitar diferencias de coma flotante.
  const MIN_FARE_CENTS = 120;
  const EXTRA_KM_CENTS = 20;
  const INCLUDED_KM = 5;
  const extraKmBlocks = Math.max(0, Math.ceil(distanceKm - INCLUDED_KM));
  const fareUsd = (MIN_FARE_CENTS + extraKmBlocks * EXTRA_KM_CENTS) / 100;
  const amountVes = Math.round(fareUsd * rateVes * 100) / 100;
  const fetchedAt = new Date().toISOString();
  const expiresAt = new Date(Date.now() + 10 * 60 * 1000).toISOString();

  return json({
    distanceKm: Math.round(distanceKm * 100) / 100,
    durationMin,
    extraKmBlocks,
    fareUsd,
    amountVes,
    rateVes,
    rateSource: 'Banco Central de Venezuela (BCV)',
    fetchedAt,
    expiresAt,
  });
});
