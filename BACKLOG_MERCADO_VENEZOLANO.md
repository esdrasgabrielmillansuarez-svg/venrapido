# Backlog ejecutable — VenRapido mercado venezolano

Companion de `PLAN_MERCADO_VENEZOLANO.md` y `COMPARATIVA_PAGOS_VE.md`.

Convierte el plan en historias con criterios de aceptación verificables. Estimación: **S = 1 punto, M = 2 puntos, L = 3 puntos**. Un sprint = 1 semana de trabajo enfocado.

## Decisiones que desbloquean el backlog

Estas tres decisiones son **entrada obligatoria** del Sprint 1. Sin ellas, el equipo puede avanzar con `mock`, pero no con proveedor real.

| ID | Decisión | Owner sugerido | Salida |
|---|---|---|---|
| D-1 | Ciudad piloto y zona | Producto | `Caracas / Chacao-Altamira` (propuesta) o alternativa |
| D-2 | Proveedor de pago primario + secundario | Tech + Finanzas | `Pabilo + VEX Pay` (propuesta) con contrato/sandbox |
| D-3 | Modelo de comisión y banco receptor | Negocio | % al conductor, cuenta, banco, RIF |

Si D-1 cambia, se recalculan zonas/tarifas. Si D-2 cambia, se reemplaza el adapter, no la UI. Si D-3 cambia, se rehace `quote-fare` y payouts.

---

## Sprint 0 — Fundamento legal y operativo

| ID | Historia | Criterios de aceptación | Pts. | Depende |
|---|---|---|:---:|---|
| VE-001 | Como operador, quiero definir la ciudad piloto para limitar alcance. | Documento de 1 página con zona, radios, paradas y densidad estimada; aprobado por Producto. | S | D-1 |
| VE-002 | Como operador, quiero validar el marco legal antes de cobrar. | Acta/reunión con municipio o abogado que diga explícitamente si se transportan personas o encomiendas; alcance del INTT documentado; RUT de permisos. | M | VE-001 |
| VE-003 | Como operador, quiero una persona jurídica y cuenta receptora. | RIF, cuenta bancaria y credenciales de banco listas para conectar al proveedor. | M | D-3 |
| VE-004 | Como conductor, quiero saber qué documentos necesito. | Checklist publicado: cédula, licencia 2.º grado, certificado médico, póliza, revisión técnica, foto, placa. | S | VE-002 |
| VE-005 | Como usuario, quiero términos y privacidad claros. | Términos, Política de Privacidad y reglamento de conductor revisados por abogado y publicados en la app. | M | VE-002 |
| VE-006 | Como operador, quiero seguros activos antes de la primera carrera. | Póliza de responsabilidad civil y checkout médico de conductores con vigencia verificable. | M | VE-004 |

**Gate de salida:** autorización o criterio legal claro + cuenta receptora + seguros. Sin esto, no se enablea el pago real.

---

## Sprint 1 — Dinero, tarifa y conciliación

| ID | Historia | Criterios de aceptación | Pts. | Depende |
|---|---|---|:---:|---|
| VE-101 | Como sistema, quiero un adapter de pago configurable para no atar la app a un proveedor. | `PAYMENT_PROVIDER` selecciona implementación; `MockPaymentAdapter` sigue funcionando; surefire: cambiar provider no modifica ningún Composable. Archivo: `PaymentAdapter.kt`. | M | D-2 |
| VE-102 | Como pasajero, quiero ver la tarifa en USD y su equivalente en Bs con la tasa BCV usada y su vigencia. | `quote-fare` devuelve `fareUsd`, `amountVes`, `rate`, `rateDate`, `source`, `expiresAt`; UI muestra "US$ x,xx (Bs y.yy)" y "Tasa BCV del día, válida hasta HH:MM". | M | VE-101 |
| VE-103 | Como sistema, quiero snapshots de tasa por carrera para auditoría. | Tabla `rate_snapshots` con `ride_id`, `rate`, `source`, `date`, `expires_at`; ninguna carrera se crea sin snapshot. | M | VE-102 |
| VE-104 | Como sistema, quiero verificar una referencia bancaria en segundos. | Edge `verify-payment` llama al proveedor; estados `pending → verified | review | failed`; latencia p95 < 10 s en sandbox. Archivo: `verify-payment/index.ts`. | L | VE-101, D-2 |
| VE-105 | Como sistema, quiero webhooks firmados e idempotencia. | Firma verificada antes de procesar; `provider_payment_id + bank_reference` únicos; reenviar el mismo webhook no cambia el estado ni notifica dos veces. | L | VE-104 |
| VE-106 | Como pasajero, quiero pagar en efectivo como flujo de primera clase. | Selector con Pago Móvil, transferencia y efectivo; en efectivo el conductor confirma cobro y el pasajero ve `cash_confirmed`. | M | VE-101 |
| VE-107 | Como pasajero, quiero un comprobante con desglose. | PDF/Pantalla con distancia, tiempo, tarifa, tasa, propina, comisión y referencia; descargable sin login extra. | M | VE-102, VE-104 |
| VE-108 | Como operador, quiero bandeja de pagos en revisión. | Lista filtrable por `review`, con tiempo pendiente y acción manual; SLA interno < 2 h. | M | VE-105 |
| VE-109 | Como sistema, quiero anti-inflación en la cotización. | Si la tasa cambia > umbral config o expira, la UI invalida el botón "Pedir moto" y pide recotizar. Umbral inicial 3 %. | S | VE-102, VE-103 |
| VE-110 | Como conductor, quiero ver mis ganancias netas. | `earnings` muestra bruto, comisión (12–15 % configurable) y neto; cuadra con `quote-fare`. Archivo: `DriverEarningsScreen`. | M | VE-102 |

**Gate de salida:** ≥95 % auto-conciliación en 50 pruebas controladas, **0 duplicados**, comprobante cuadrado.

---

## Sprint 2 — Producto localizado y acceso

| ID | Historia | Criterios de aceptación | Pts. | Depende |
|---|---|---|:---:|---|
| VE-201 | Como pasajero, quiero iniciar sesión con mi número venezolano. | Validación `+58`, formato de 10 dígitos, normalización a `58...`; el OTP demo se elimina en build de producción. Archivo: `AuthScreens.kt`. | M | - |
| VE-202 | Como pasajero, quiero recibir el OTP por WhatsApp con SMS de respaldo. | Proveedor configurable; expiración 5 min; 3 intentos; logged sin código en claro. | L | VE-201 |
| VE-203 | Como conductor, quiero registrar cédula y RIF/vueltos con datos locales. | Campos `V/E`, `J/G`, banco emisor, teléfono afiliado a Pago Móvil; validación con regex y mensaje en español. | M | VE-004 |
| VE-204 | Como pasajero, quiero entender cómo pagar antes de pedir. | Pantalla de instrucciones con datos bancarios, monto exacto, referencia y botón "Ya pagué". | S | VE-106 |
| VE-205 | Como pasajero, quiero una UI usable con datos lentos. | Timeouts con reintento, estados de carga explícitos, sin bloqueos indefinidos; mapa fallback ya existe (`DemoMap`). | M | - |
| VE-206 | Como pasajero, quiero copys en español venezolano validados. | 10 pasajeros completan el flujo sin preguntar qué significa "moto", "parada" o "vuelto". | S | VE-204 |
| VE-207 | Como operador, quiero ocultar el OTP demo en release. | Build `release` compila sin `428163` visible; `mock` solo en `debug`. | S | VE-202 |
| VE-208 | Como pasajero, quiero ver el estado del pago en el tracking. | Badge `Pagado / En revisión / Efectivo confirmado` dentro de `TrackingScreen`, sin salir de la pantalla. | S | VE-104, VE-106 |

**Gate de salida:** prueba de usabilidad con 10 pasajeros y 5 conductores sin explicación previa.

---

## Sprint 3 — Mapas y operación en vivo

| ID | Historia | Criterios de aceptación | Pts. | Depende |
|---|---|---|:---:|---|
| VE-301 | Como pasajero, quiero ver el mapa real cuando haya API key. | `GoogleMap` reemplaza a `DemoMap` por config; sin key se mantiene fallback; keys restringidas por SHA/package. Archivo: `Common.kt`. | L | Google Cloud |
| VE-302 | Como sistema, quiero calcular ETA con dos ruedas. | Probar `TRAVEL_MODE=TWO_WHEELER` en Routes API; si no aplica, factor local calibrado; error < 2 min en 80 % de 30 carreras. | L | VE-301 |
| VE-303 | Como pasajero, quiero poner direcciones por punto de referencia. | Autocomplete + catálogo de paradas conocidas; selecting "Altamira" resuelve lat/lng. | M | VE-301 |
| VE-304 | Como conductor, quiero compartir mi ubicación en background. | Foreground service con notificación persistente; `POST_NOTIFICATIONS` solicitado en Android 13+; batería aceptable en 2 h de prueba. | L | VE-004 |
| VE-305 | Como sistema, quiero publicar posición cada 5–10 s a PostGIS. | `driver_locations` con índice GiST; `nearby_drivers()` devuelve conductores en radio configurado; índice usado en explain plan. | M | VE-304 |
| VE-306 | Como conductor, quiero recibir la solicitud con teléfono bloqueado. | FCM alta prioridad con deep link "Aceptar"; tiempo de entrega p95 < 3 s en test. | L | VE-304, Firebase |
| VE-307 | Como operador, quiero geofences por zona piloto. | Alerta si el conductor sale de la zona; registro en `incidents`. | M | VE-001, VE-305 |
| VE-308 | Como pasajero, quiero ver avance en vivo sin recargar. | Posición del conductor actualizada en tracking con WebSocket/polling y fallback visual. | M | VE-305 |

**Gate de salida:** ETA con error < 2 min en el 80 % y aceptación < 60 s en carreras piloto.

---

## Sprint 4 — Conductor, seguridad y pagos a conductor

| ID | Historia | Criterios de aceptación | Pts. | Depende |
|---|---|---|:---:|---|
| VE-401 | Como conductor, quiero subir documentos y ser aprobado. | Carga cifrada, estado `pending|approved|rejected`, aprobación humana < 24 h. | L | VE-004 |
| VE-402 | Como sistema, quiero bloquear documentos vencidos. | Job diario que suspende al conductor si licencia/póliza/revisión venció; notificación WhatsApp. | M | VE-401 |
| VE-403 | Como pasajero, quiero un botón SOS. | SOS visible en tracking con confirmación; envía ubicación a soporte; registro en `incidents`. | M | VE-203 |
| VE-404 | Como pasajero, quiero compartir mi viaje. | Link con ubicación en vivo y ETA, válido solo durante la carrera. | S | VE-403 |
| VE-405 | Como pasajero y conductor, quiero calificarnos. | Rating 1–5 + comentario opcional; se aplica a la carrera cerrada. Ya existe pantalla `RateScreen`, conectar al backend. | S | VE-110 |
| VE-406 | Como operador, quiero suspender por incidente. | Flag en conductor, bloqueo inmediato para nuevas ofertas y auditoría de quién suspendió. | M | VE-403 |
| VE-407 | Como conductor, quiero reclamar al final del día el saldo de mi billetera. | Billetera con neto acreditado por carrera conciliada; reclamo diario con referencia idempotente, destino del perfil y estado `pending|paid`; abono por Pago Móvil/transferencia. | L | VE-110, D-3 |
| VE-408 | Como operador, quiero incentivos por franja horaria. | Regla config por hora/zona, con techo; nunca guerra de precios permanente. | M | VE-102 |

**Gate de salida:** 30 conductores activos con documentos vigentes, rotación D7 < 30 %.

---

## Sprint 5 — Go-to-market

| ID | Historia | Criterios de aceptación | Pts. | Depende |
|---|---|---|:---:|---|
| VE-501 | Como operador, quiero publicar en Play Console. | Cuenta US$ 25, listing, capturas reales del flujo, ASO: "moto taxi Caracas", "pago móvil", "envío de paquetes". | M | Gates anteriores |
| VE-502 | Como pasajero, quiero un cupón de primera carrera. | 3 cupones por usuario, descuento en Bs con tasa snapshot, límite de uso. | M | VE-102 |
| VE-503 | Como conductor, quiero referir otros conductores. | Código de referido, bono de activación tras N carreras válidas. | M | VE-401 |
| VE-504 | Como operador, quiero soporte por WhatsApp con SLA. | Botón de soporte en app, respuesta < 5 min en carrera activa, conciliación manual < 2 h. | S | VE-108 |
| VE-505 | Como operador, quiero un dashboard interno. | Carreras, aceptación, cancelaciones, pagos pendientes, incidentes, payouts; actualización < 1 min. | L | VE-108, VE-305 |
| VE-506 | Como operador, quiero medir KPIs del MVP. | Panel con los 8 KPIs del plan; umbrales de alerta configurados. | M | VE-505 |

**Gate de salida:** 200 carreras/semana, cancelación < 8 %, tiempo de aceptación < 60 s.

---

## Sprint 6 — Expansión (post-MVP)

| ID | Historia | Criterios de aceptación | Pts. | Depende |
|---|---|---|:---:|---|
| VE-601 | Como operador, quiero replicar por ciudad. | Parámetros de tarifa/zona/regulación por `city_id`, sin fork del código. | M | VE-505 |
| VE-602 | Como pasajero, quiero enviar un mandadito. | Mismo matching, flujo de entrega con prueba (foto/firma) y otro esquema de pago. | L | VE-305 |
| VE-603 | Como pasajero, quiero pagar con USDT/Zelle. | Método complementario con control cambiario y cumplimiento; no sustituye Bs. | L | VE-104, legal |
| VE-604 | Como empresa, quiero servicio B2B. | Farmacias/supermercados/cobranza con cuenta de cliente y facturación. | L | VE-505 |

---

## Dependencias críticas

```text
D-1/2/3 ──> Sprint 0 ──> VE-101 ──> VE-102/103 ──> VE-104/105 ──> VE-106/107/108
                                      │
                                      └──> VE-110 ──> VE-407

VE-201/202 ──> VE-203 ──> VE-403/404 ──> VE-406
VE-301 ──> VE-302/303 ──> VE-304 ──> VE-305 ──> VE-306/307/308
VE-401 ──> VE-402 ──> VE-408
VE-505 ──> VE-506 ──> VE-601/604
```

**Ruta crítica:** decisiones D-2/D-3 → VE-101 → VE-104/VE-105 → VE-107 → Play Console. Si el sandbox del proveedor se retrasa, el equipo avanza con VE-102/103/106/109 en `mock` y no se detiene.

## Definition of Done

Toda historia se cierra solo si:

1. Criterios de aceptación verificados con evidencia (test, captura, log o métrica).
2. Test unitario o de integración cuando toque dinero, tasa o idempotencia.
3. `./gradlew assembleDebug && ./gradlew testDebugUnitTest && ./gradlew lintDebug` en verde.
4. Sin secretos en el cliente; keys solo en Edge Functions / variables de entorno.
5. Copy en español revisado; mensajes de error accionables.
6. Si toca pago: bitácora de auditoría con `ride_id`, `provider_payment_id`, `reference`, `status`, `rate`.

## MoSCoW para el MVP

- **Must:** VE-001–005, VE-101–110, VE-201–208, VE-301, VE-304–306, VE-401–405, VE-501.
- **Should:** VE-006, VE-302, VE-303, VE-307, VE-308, VE-406–408, VE-502–506.
- **Could:** VE-206, VE-408, VE-603.
- **Won't (por ahora):** VE-601–604, USDT como método principal, tarjetas VPOS.

## Próxima acción concreta

1. Confirmar D-1, D-2 y D-3 en una reunión de 30 minutos.
2. Pedir sandbox a **Pabilo** y **VEX Pay** (y cotización a Chinchin) con el cuestionario de 8 preguntas de `COMPARATIVA_PAGOS_VE.md`.
3. Abrir VE-101 y VE-102 en paralelo: adapter configurable + `quote-fare` con `rate_snapshots`.
4. Mantener el APK demo ejecutándose con `MockPaymentAdapter` hasta que el sandbox devuelva su primer `verified`.
