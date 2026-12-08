# Comparativa de proveedores de pago para VenRapido (Venezuela)

Fecha de verificación: **26/11/2026**. Fuentes públicas de cada proveedor. Los precios pueden cambiar; pedir cotización escrita antes de firmar.

## Resumen ejecutivo

**Recomendación para el MVP:** usar **Pabilo como proveedor primario de verificación** y **VEX Pay como secundario** para C2P, payouts y USDT. Mantener **Chinchin como alternativa fuerte** si se confirma la tarifa estándar del 2 % y la documentación de producción. **Cachicamo** encaja si ya existe cuenta jurídica y se quiere ERP/vueltos por banco específico. **ViPPO** es útil para billetera y vueltos, pero su precio no es público.

Traducido a arquitectura: no elegir un proveedor en la UI. Elegirlo en `supabase/functions/verify-payment/index.ts` mediante `PAYMENT_PROVIDER`, con capability flags y firma de webhook verificada en servidor.

### Por qué Pabilo primero

- Verifica **Pago Móvil y transferencia contra el movimiento bancario real**, sin capturas.
- Acepta **cuentas personales o jurídicas** desde el primer día (útil antes de completar el RIF).
- API REST, SDK TS oficial y webhooks firmados con `PABILO_WEBHOOK_SECRET`.
- Planes públicos desde **US$ 10/mes** con API y verificaciones; no exige Enterprise para arrancar.
- Detecta reutilización de referencias (`isNew`) — clave para "0 duplicados cobrados".

### Por qué VEX Pay como respaldo

- Cubre C2P, Pago Móvil, débito inmediato, checkout, payouts, marketplace splits, USDT/USDC y COP en una sola API.
- Idempotencia explícita (`Idempotency-Key`), webhooks firmados y SDKs Node/Python/PHP.
- **Contra:** comisión pública más alta (3,5 % + US$ 0,25, mínimo US$ 1) y VPOS/tarjetas temporalmente no disponibles.

## Tabla comparativa

| Proveedor | Modelo principal | Métodos | Cobertura / bancos | Webhook y firma | Sandbox | Precio público | Encaje VenRapido | Riesgo principal |
|---|---|---|---|---|---|---|---|---|
| **Pabilo** | Conciliación por lectura bancaria | Pago Móvil, transferencia, C2P, vueltos, links | BDV, Mercantil, Banesco, Provincial, Bancaribe, Banco Plaza, Binance; `GENERIC` para la mayoría, `MOVIL_PAY` para Mercantil/BDV Jurídico/Banesco | POST firmado, `PABILO_WEBHOOK_SECRET`; eventos `paid`; `isNew` anti-duplicados | Documentado (`Sandbox/Test`, cuenta de prueba) | US$ 10 / 15 / 30 por mes (B2B Directo, jun-2026) | **Mejor arranque** para verified-then-deliver | Límites de "consolidaciones" por plan; reintentos de webhook no garantizados |
| **VEX Pay** | Gateway + balance + liquidación | C2P, Pago Móvil, débito, checkout, payouts, USDT/USDC, COP | Catálogo vía `GET /v1/banks`; BCV/market rate vía `GET /v1/quote` | Webhooks firmados, `Idempotency-Key` en POST, lookup por payment ID | Sí, llaves de test; revisión antes de live | 3,5 % + US$ 0,25; mín. US$ 1 (12-nov-2026). Gratis sin mensualidad en plan básico | Ideal para **payout a conductores**, splits y stablecoins | Costo por carrera alto; VPOS caído temporalmente |
| **Chinchin** | PSP/ITFB con pasarela + wallet | Pago Móvil, débito interbancario, tarjetas, wallet Chinchin, payouts | `GET /payment_methods` dinámico; `GET /banks` (base `/cutl/`) | **HMAC SHA-384** (`path+nonce+body`), webhooks obligatorios, reintenta hasta 10 veces | Sí, credenciales Sandbox y simuladores | Tarifa estándar anunciada **2 %**; validar por método | Muy bueno para **reparto de fondos** (ya lista INTT/PedidosYa/Yango en su web) | Documentación marcada como confidencial; requiere verificación técnica de webhook por correo |
| **Cachicamo** | ERP/POS con conciliación nativa | Pago Móvil P2C, C2P, débito, crédito/vueltos, efectivo, Zelle manual | BDV, BVC, Mercantil, BNC, BT. Casi todas exigen **cuenta jurídica + credenciales del banco** | API Token (`Integraciones`), webhooks documentados | No claramente público | **No publicado** | Fase 2 si el negocio ya es persona jurídica y quiere vueltos por banco | Dependencia fuerte de un banco; documentación de API más cerrada |
| **ViPPO** | Billetera + botones de pago + validación | Validación Pago Móvil/transferencia, Cobro Móvil C2P, vueltos, tarjetas, tasa BCV | Validación: Bancaribe, Plaza, Banesco, BDW; billetera: 9 bancos (Bancaribe, Caroní, BDV, Mercantil, BNC, Plaza, Banesco, Banplus, Provincial) | API REST con `apikey` + `account`; webhooks no destacados en la doc pública | Sí: `omi.vippo.mobi` → `yvi.vippo.mobi` | **No publicado** ("sin comisiones" en prensa de 2022, no confirmar como pricing actual) | Alternativa para vueltos y cobro por botón/QR | Cobertura de validación más limitada; pricing opaco |

Fuentes: [Pabilo verify](https://pabilo.app/docs/verify-payments), [Pabilo precios](https://pabilo.app/blog/planes-y-precios), [Pabilo webhooks](https://pabilo.app/docs/webhooks), [VEX Pay overview](https://docs.vexpay.app/), [VEX Pay precios](https://vexpay.app/), [VEX Pay API ref](https://docs.vexpay.app/llms.txt), [Chinchin docs](https://docs.pagochinchin.com/), [Chinchin FAQ](https://docs.pagochinchin.com/faq), [Chinchin empresa](https://chinchin.ve/), [Cachicamo conciliación](https://docs.cachicamo.app/payments/venezuela), [ViPPO developers](https://developers.vippo.mobi/), [ViPPO sitio](https://vippo.mobi/).

## Matriz de decisión

Puntuación 1 (bajo) a 5 (alto), orientada a VenRapido MVP. No es un ranking absoluto; depende del banco receptor y del contrato.

| Criterio | Pabilo | VEX Pay | Chinchin | Cachicamo | ViPPO |
|---|:---:|:---:|:---:|:---:|:---:|
| Verificación en segundos | 5 | 5 | 4 | 4 | 3 |
| Cobertura bancaria | 4 | 4 | 4 | 3 | 3 |
| Cuenta personal para arrancar | 5 | 3 | 3 | 2 | 3 |
| C2P / cobro iniciado por comercio | 3 | 5 | 5 | 5 | 5 |
| Payout a conductor / vueltos | 3 | 5 | 5 | 5 | 5 |
| Webhooks + idempotencia | 4 | 5 | 5 | 3 | 3 |
| Precio público y predecible | 5 | 3 | 4 | 1 | 1 |
| Facilidad de contratación | 5 | 4 | 3 | 3 | 3 |
| Cumplimiento regulatorio visible | 3 | 4 | 5 | 4 | 4 |
| **Total** | **37** | **38** | **38** | **30** | **29** |

El empate técnico entre VEX Pay y Chinchin se rompe por **arranque**: Pabilo permite empezar con cuenta personal y API en días; VEX/Chinchin exigen más revisión. Por eso la recomendación es **Pabilo primero, VEX Pay segundo**, con Chinchin en la terna si el contrato confirma 2 % y abre producción.

## Coste estimado por carrera

Supuesto: tarifa Bs equivalente a US$ 1,50. Solo comisión del proveedor, sin comisión de la app.

| Proveedor | Cálculo | Coste aprox. |
|---|---|---|
| Pabilo | US$ 10/mes + 200 consolidaciones → US$ 0,05/carrera al tope | **~US$ 0,05** + plan |
| VEX Pay | 3,5 % de 1,50 + 0,25 = 0,0525 + 0,25 | **~US$ 0,30** |
| Chinchin | 2 % de 1,50 | **~US$ 0,03** |
| Cachicamo / ViPPO | Sin tarifa pública | Pedir cotización |

Nota: la Gaceta Oficial 43.427 (31-jul-2026) fijó comisiones bancarias C2P máximas de 1,50 % interbancario / 1,75 % mismo banco, mínimo Bs 14, según reseñas de prensa. **Validar con el banco y el abogado antes de presupuestar**; no es fuente primaria consultada aquí.

## Cómo queda el adapter

El contrato actual `PaymentAdapter` ya separa UI y proveedor. Propuesta de configuración en la Edge Function:

```ts
PAYMENT_PROVIDER=pabilo|vexpay|chinchin|cachicamo|vippo|mock
PAYMENT_WEBHOOK_SECRET=...        // distinto por proveedor
PAYMENT_API_KEY=...               // servidor únicamente
PAYMENT_BANK_ACCOUNT_ID=...       // userBankId / cuenta receptor
RATE_SOURCE=bcv|market
RATE_MAX_AGE_MIN=10
```

Capacidades que debe exponer el adapter, no el proveedor:

| Capacidad | Pabilo | VEX Pay | Chinchin | Cachicamo | ViPPO |
|---|:---:|:---:|:---:|:---:|:---:|
| `verifyByReference` | ✅ | ✅ | ✅ (vía orden) | ✅ | ✅ |
| `createCharge` (C2P) | ✅ | ✅ | ✅ | ✅ | ✅ |
| `payout` | ✅ (vueltos) | ✅ | ✅ | ✅ | ✅ |
| `rateQuote` | ✅ | ✅ | parcial | ✅ (BCV) | ✅ |
| `signedWebhook` | ✅ | ✅ | ✅ HMAC-SHA384 | ✅ | parcial |
| `idempotencyKey` | `isNew` | `Idempotency-Key` | nonce + firma | referencia bloqueada | por transacción |

Reglas obligatorias en `verify-payment`:

1. Verificar firma del webhook **antes** de confiar en el payload.
2. Guardar `provider_payment_id` + `bank_reference` con constraint único.
3. Idempotencia: si la referencia ya está `verified`, no despachar segunda vez.
4. Guardar `rate`, `rate_date`, `source`, `expires_at` en la carrera.
5. Nunca devolver la API key al cliente; la app solo ve `pending | verified | review | failed`.

## Preguntas para pedir en el sandbox

1. ¿La cuenta jurídica tarda menos de 5 días hábiles en aprobarse?
2. ¿El webhook incluye monto, banco emisor, teléfono/cédula del pagador y timestamp?
3. ¿Cuál es la política exacta de reintentos y cómo se consulta un evento perdido?
4. ¿Se puede verificar con **solo referencia** para el banco receptor elegido?
5. ¿Hay límite diario/mensual por cuenta compatible con 200 carreras/semana?
6. ¿El payout a conductor es Pago Móvil, transferencia o wallet? ¿Coste y SLA?
7. ¿La tasa viene con fecha y fuente auditables para el comprobante?
8. ¿Qué pasa si el cliente paga antes de que exista la orden (pago asíncrono)?

## Decisión pendiente

Elegir **primario y secundario** con estas tres respuestas:

- Banco receptor real de la empresa (define cobertura y campos obligatorios).
- ¿Se aceptará cuenta personal al inicio o ya hay RIF + cuenta jurídica?
- ¿Se necesita payout a conductores desde el día 1 o en Fase 2?

Con eso se fija `PAYMENT_PROVIDER` y se activará el backlog de la Fase 1.
