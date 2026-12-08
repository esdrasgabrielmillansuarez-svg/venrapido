# Plan de adaptación al mercado venezolano — VenRapido

## 1. Objetivo y supuestos

Convertir el prototipo nativo Android/Kotlin en un MVP de mototaxi para Venezuela con:

- Tarifas fijadas en **dólares (USD)** y cobradas en **bolívares (Bs)** con snapshot de la tasa BCV.
- **Conciliación bancaria real** detrás de `PaymentAdapter`, sin credenciales en la app.
- Operación legal en una ciudad piloto, empezando por Caracas.
- Dependencia mínima de datos móviles y compatible con teléfonos de gama baja (`minSdk 24`).

Supuesto de partida: el equipo puede constituir persona jurídica con RIF y cuenta bancaria empresarial. Sin eso, C2P, vueltos y retiros a conductores no son viables.

## 2. Realidad del mercado (verificado 26/11/2026)

| Tema | Hallazgo | Implicación para VenRapido |
|---|---|---|
| Tipo de cambio | BCV ≈ **924,35 Bs/USD** (26/11/2026). Inflación octubre 6,2% mensual, 245,5% acumulada. | La tarifa se fija en USD; el cobro en Bs se deriva de un snapshot BCV tomado al pedir y se muestra en pantalla con su vigencia. |
| Competencia | Viaje moto 1,2 km en Caracas: Yango ~US$ 0,31, Ridery ~US$ 0,98, Yummy ~US$ 1,29 (Feb 2026). 9 km: Yango US$ 2,10, Yummy US$ 3,20, Ridery US$ 3,11. | Competir por confianza/pago/seguridad, no solo por precio. Yummy ya opera en 20+ ciudades y tiene "Mandaditos". |
| Pagos | Veripay es SaaS peruano (S/, SUNAT, API solo Enterprise). Alternativas locales: Pabilo, ViPPO, VEX Pay, Cachicamo, Chinchin. | Reemplazar Veripay por proveedor venezolano detrás del adapter. |
| Métodos | Pago Móvil P2C, transferencia, C2P con token del cliente, débito inmediato, vueltos, USDT/Zelle según app. | MVP: Pago Móvil + transferencia + efectivo. Fase 2: USDT/Zelle/C2P. |
| Regulación | Caracas aprobó ordenanza de mototaxis en 2024. INTT (ago 2026) exige autorización, registro, escuela de conductores, seguros e inspecciones a plataformas de deliveries/encomiendas. | designing compliance desde el día 1; validar alcance con abogado para transporte de personas. |
| Mapas | Google Maps VE tiene buena cobertura en tiles, geocoding, tráfico, ruta en auto y caminata. Sin Street View oficial. Navigation SDK parcial. | Usar Google Maps, pero con direcciones por puntos de referencia y fallback visual; validar ruta two-wheeler en Routes API. |
| Usuarios | Competidores aceptan efectivo, Zelle, Pago Móvil y USDT (ej. ZAS en Táchira, comisión 15%). | No obligar al pago digital: el efectivo debe ser un flujo de primera clase. |

Fuentes: [BCV](https://www.bcv.org.ve/estadisticas/tipo-de-cambio-de-referencia-0), [Bloomberg Línea](https://www.bloomberglinea.com/latinoamerica/venezuela/venezuela-endurece-las-reglas-para-las-plataformas-de-delivery-y-sus-repartidores/), [Pabilo](https://pabilo.app/docs), [ViPPO](https://developers.vippo.mobi/), [VEX Pay](https://docs.vexpay.app/llms.txt), [Cachicamo](https://docs.cachicamo.app/payments/venezuela), [Google Maps coverage](https://developers.google.com/maps/coverage).

## 3. Posicionamiento recomendado

**"La moto que llega y el pago que sí se confirma"**.

Diferenciadores, en este orden:

1. **Pago confiable**: referencia verificada contra movimiento bancario, no captura de pantalla.
2. **Tarifa transparente**: precio en USD + equivalente en Bs con la tasa BCV usada y vigencia de la cotización.
3. **Conductor verificado**: documentos, placa, foto, calificación y póliza vigente.
4. **Seguridad**: SOS, compartir viaje, chat y soporte por WhatsApp.
5. **Baja fricción**: OTP por WhatsApp con SMS de respaldo, flujo usable con datos lentos.

No competir de entrada por ser el más barato: Yango ya fija el piso. Competir por "no me van a cobrar dos veces / no me van a dejar tirado / sé quién viene".

## 4. Roadmap por fases

### Fase 0 — Fundamento legal y de negocio (1–2 semanas)

- [ ] Definir ciudad piloto: **Caracas (Chacao/Altamira/Los Palos Grandes)** por densidad y zona ya modelada en el demo.
- [ ] Constituir persona jurídica, RIF y cuenta bancaria empresarial.
- [ ] Reunión con INTT/municipio: confirmar permisos para transporte de personas vs. encomienda.
- [ ] Contratar póliza de responsabilidad civil y seguro médico de conductores.
- [ ] Diseñar proceso de documentación del conductor: cédula, licencia de segundo grado, certificado médico, póliza, revisión técnica.
- [ ] Redactar Términos, Política de Privacidad y reglamento de conductor.

**Gate:** autorización o criterio legal claro para operar en la zona piloto.

### Fase 1 — Dinero y conciliación (2–3 semanas)

- [ ] Seleccionar proveedor primario + secundario:
  - **Pabilo / ViPPO**: arranque rápido, verificación por referencia, webhooks firmados, tasa BCV.
  - **VEX Pay**: si se quiere C2P, débito inmediato y stablecoins desde el inicio.
  - **Cachicamo**: si ya hay cuenta jurídica en BDV/BVC/Mercantil/BNC/BT.
  - **Chinchin**: alternativa con API REST y HMAC SHA-384.
- [ ] Implementar `ProviderPaymentAdapter` en `android/app/src/main/kotlin/com/venrapido/app/data/PaymentAdapter.kt`, manteniendo `MockPaymentAdapter` para demo/tests.
- [ ] Mover toda lógica sensible a `supabase/functions/verify-payment/index.ts`: API key solo en servidor, firma HMAC, idempotencia por referencia, auditoría.
- [ ] Añadir estados de pago: `pending`, `verified`, `review`, `failed`, `refunded`, `cash_confirmed`.
- [ ] Servicio de tasa BCV con snapshot por carrera: guardar `rate`, `rate_date`, `source`, `expires_at`.
- [ ] Regla anti-inflación: cotización válida 5–10 min; recalcular si la tasa cambia > umbral definido.
- [ ] Flujo de **efectivo**: conductor confirma cobro, admin cuadra caja, pasajero ve "pagado en efectivo".
- [ ] Comprobante/PDF con desglose: distancia, tiempo, tarifa, tasa, propina, comisión.

**Gate:** ≥95% de pagos digitales auto-conciliados en prueba controlada y 0 duplicados cobrados.

### Fase 2 — Producto localizado (2 semanas)

- [ ] Reemplazar el OTP demo por WhatsApp Business API/proveedor local, con SMS de respaldo. Eliminar el código visible en `OtpScreen`.
- [ ] Campos y validaciones venezolanas: `+58`, cédula `V/E`, RIF `J/G`, banco emisor y teléfono afiliado a Pago Móvil.
- [ ] Selector de método de pago en `PaymentScreen`: Pago Móvil, transferencia, efectivo; USDT/Zelle en fase posterior.
- [ ] Explicación visual de "cómo pagar": datos bancarios, referencia, monto exacto, botón de "Ya pagué".
- [ ] Botón **SOS** y **Compartir viaje** en tracking; línea de emergencia y soporte.
- [ ] Modo datos lentos: UI ligera, reintentos, encolado local y caché de mapa cuando no haya red.
- [ ] Tipografía y copys en español venezolano: "moto", "parada", "vuelto", "chamo/a" solo si validamos con usuarios.

**Gate:** prueba de usabilidad con 10 pasajeros y 5 conductores sin explicación previa.

### Fase 3 — Mapas y operación en vivo (2–3 semanas)

- [ ] Sustituir `DemoMap` por Google Maps SDK once exista API key; mantener fallback ilustrativo para tests.
- [ ] Validar en Routes API si VE soporta `TRAVEL_MODE=TWO_WHEELER`; si no, calibrar ETA con factor local.
- [ ] Geocoding por puntos de referencia y paradas conocidas, no solo direcciones formales.
- [ ] Foreground service de ubicación del conductor con notificación persistente y permisos `POST_NOTIFICATIONS`.
- [ ] Publicación de posición a PostGIS cada 5–10 s y `nearby_drivers()` para matching.
- [ ] FCM de alta prioridad para solicitudes con teléfono bloqueado; deep link "Aceptar".
- [ ] Zonas, geofences y paradas autorizadas; alerta si el conductor sale de zona.

**Gate:** ETA con error < 2 min en el 80% de carreras piloto.

### Fase 4 — Conductor y seguridad (3 semanas)

- [ ] Onboarding con carga de documentos y aprobación humana en <24 h.
- [ ] Certificado/aptitud y formación vial; registro de vencimientos con bloqueo automático.
- [ ] Revisión técnica periódica y checklist de casco, placa y póliza.
- [ ] Calificación bidireccional, reportes y suspensión por incidentes.
- [ ] Comisión transparente: propuesta inicial **12–15%** por carrera (ZAS usa 15%).
- [ ] Incentivos por horario de baja oferta, no guerra de precios permanente.
- [x] Billetera de conductor en la demo: saldo USD/Bs y reclamo al final del día con estado `Solicitado → Pagado`.
- [ ] Abono real por Pago Móvil/transferencia desde la billetera (C2P requiere cuenta jurídica).

**Gate:** 30 conductores activos con documentos vigentes y rotación D7 < 30%.

### Fase 5 — Go-to-market (4 semanas)

- [ ] Play Console (US$ 25 único), listing conCapturas del flujo real y ASO: "moto taxi Caracas", "pago móvil", "envío de paquetes".
- [ ] Alianzas con cooperativas/paradas y gremios de motorizados de Chacao.
- [ ] Campaña conductor-first: referidos, bonos de activación, soporte por WhatsApp.
- [ ] Campaña pasajero: 3 cupones para primera carrera, enfocados en "pago verificado".
- [ ] SLA de soporte: respuesta < 5 min por carrera activa; conciliación manual en < 2 h.
- [ ] Dashboard interno: carreras, aceptación, cancelaciones, pagos pendientes, incidentes.

**Gate:** 200 carreras/semana, <8% cancelación, tiempo de aceptación <60 s.

### Fase 6 — Expansión (post-MVP)

- [ ] Réplica por ciudad con parámetros locales de tarifa, zonas y regulación.
- [ ] Mandaditos/encomiendas: mismo motor de matching, otro flujo de pago y prueba de entrega.
- [ ] USDT/Zelle como método complementario, con control cambiario y cumplimiento.
- [ ] B2B: farmacias, supermercados, cobranza, mensajería.

## 5. Cambios concretos en el código actual

| Archivo | Cambio |
|---|---|
| `android/app/src/main/kotlin/com/venrapido/app/data/PaymentAdapter.kt` | Añadir `ProviderPaymentAdapter` y `CashPaymentAdapter`; enums de estado; `rateSnapshot`. |
| `android/app/src/main/kotlin/com/venrapido/app/data/Models.kt` | `paymentMethod`, `currency`, `rate`, `rateDate`, `bank`, `driverDocStatus`. |
| `android/app/src/main/kotlin/com/venrapido/app/ui/screens/PaymentScreens.kt` | Selector de método, instrucciones bancarias, invalidación de cotización, comprobante. |
| `android/app/src/main/kotlin/com/venrapido/app/ui/screens/AuthScreens.kt` | OTP real por WhatsApp; quitar código demo en producción. |
| `android/app/src/main/kotlin/com/venrapido/app/ui/components/Common.kt` | `DemoMap` queda como fallback; añadir SOS/compartir en pantallas de tracking. |
| `android/app/src/main/AndroidManifest.xml` | Foreground service de ubicación, manejo de `POST_NOTIFICATIONS`, network security config. |
| `supabase/functions/verify-payment/index.ts` | Proveedor configurable, HMAC, idempotencia, auditoría, snapshots de tasa. |
| `supabase/functions/quote-fare/index.ts` | Motor de tarifa en USD con conversión a Bs, vigencia, reglas de inflación y comisión. |
| `supabase/schema.sql` | Tablas de `payment_methods`, `rate_snapshots`, `driver_documents`, `incidents`, `payouts`. |

## 6. Hipótesis de tarifa a validar

Regla definida para el piloto (no copiar el precio mínimo de Yango):

- **US$ 1,20 fijos hasta 5 km**, sin importar el tiempo de espera.
- **US$ 0,20 por cada kilómetro iniciado** por encima de 5 km (5,1 km cobra un bloque; 6,0 km sigue cobrando uno; 6,1 km cobra dos).
- Tarifa en USD convertida a Bs con la instantánea BCV vigente; propina opcional.
- Recargo por demanda alta con techo y explicación en pantalla (pendiente de decidir).
- Comisión al conductor 12–15% (demo: 15%).

La misma fórmula está en `fareUsdForDistance()` (app) y en `supabase/functions/quote-fare` (Edge Function). Validar con 50 carreras piloto antes de fijar tarifa definitiva. El objetivo es margen + retención, no ser el más barato.

## 7. KPIs y métricas de control

| Métrica | Meta MVP |
|---|---|
| Tiempo de aceptación | < 60 s |
| Error de ETA | < 2 min en 80% de viajes |
| Auto-conciliación de pago | ≥ 95% |
| Duplicados/reclamos por pago | 0 |
| Cancelación | < 8% |
| Documentos de conductor vigentes | 100% |
| Tickets por carrera | < 0,05 |
| Retención conductor D7 | > 70% |

## 8. Riesgos principales

| Riesgo | Mitigación |
|---|---|
| Cambio de regulación del INTT | Cumplimiento desde Fase 0; abogado local y relación con gremios. |
| Inflación y tasa cambiante | Tarifa en USD con snapshot BCV por carrera, vigencia corta y recálculo transparente. |
| Fraude con comprobantes | Verificación contra banco; nunca aceptar capturas como prueba. |
| Falta de datos/cobertura | Modo offline, mapa ligero, OTP por WhatsApp, reintentos. |
| Seguridad del pasajero/conductor | SOS, share-trip, verificación, seguro, bloqueo por incidentes. |
| Guerra de precios | Diferenciarse por pago y confianza; incentivos por franja horaria. |

## 9. Próximos 7 días

1. Elegir ciudad piloto y confirmar abogado/permiso.
2. Pedir sandbox de **Pabilo o ViPPO** y de **VEX Pay** como respaldo.
3. Definir tarifa base con 10 conductores y 10 pasajeros entrevistados.
4. Crear cuenta Google Cloud, activar Maps/Routes/FCM y restringir keys.
5. Migrar `MockPaymentAdapter` a una interfaz con proveedor real sin borrar el mock.
6. Añadir `rate_snapshots` y `payment_methods` al schema.
7. Preparar guion de onboarding de conductores y checklist de documentos.

---

Decisión pendiente del equipo: **proveedor de pago primario**, **ciudad piloto** y **modelo de comisión**. Con esas tres respuestas, este plan se convierte en backlog ejecutable.
