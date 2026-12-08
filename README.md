# VenRapido

App de moto taxi estilo Yummy/Yapp para Venezuela, con conciliación automática de pagos en bolívares.

## Estado

- `android/` — app nativa **Kotlin + Jetpack Compose** (Android-only). Es la app real; compila y se ejecuta en Linux con JDK 17 + Android SDK.
- `prototype/index.html` — prototipo navegable, sin dependencias. Se conserva como referencia de UX; ábrelo con `python3 -m http.server 8000` y entra a `http://localhost:8000/prototype/`.
- `supabase/` — esquema SQL con PostGIS y Edge Functions (`quote-fare`, `match-driver`, `notify-driver`, `verify-payment`).
- El demo usa un mapa dibujado con Compose y un `MockPaymentAdapter`, así que **no requiere API keys** para ejecutarse.

### Documentos de mercado y ejecución

- `PLAN_MERCADO_VENEZOLANO.md` — diagnóstico, posicionamiento, fases, tarifas, KPIs y riesgos.
- `COMPARATIVA_PAGOS_VE.md` — Pabilo, VEX Pay, Chinchin, Cachicamo y ViPPO con costes, webhooks y recomendación de adapter.
- `BACKLOG_MERCADO_VENEZOLANO.md` — sprints, historias VE-001…VE-604, criterios de aceptación y dependencias.

## Hallazgo sobre Veripay (verificado en el navegador interno, 26/11/2026)

`veripay.lat` existe, pero **no es la API bancaria venezolana descrita inicialmente**:

| Punto | Realidad del sitio |
|---|---|
| Origen | SaaS peruano ("Hecho en Perú", contacto +51 924 138 978) |
| Precios | S/ 81, S/ 176, S/ 329, S/ 589, desde S/ 1.770/mes (IGV 18 %, SUNAT) |
| Captura | Agente IA por **WhatsApp / correo**, no formulario de referencia en la app |
| Conciliación | Contrasta comprobante contra movimientos por **sync periódica** o carga Excel/TXT |
| Integración | API/webhook de integración aparece en el plan **Enterprise** |
| Movimiento de dinero | No mueve dinero; solo lectura |

Por eso el pago está detrás de `PaymentAdapter`: hoy usa un mock; en producción se conecta a `verify-payment`, donde se cambia el proveedor por configuration sin tocar la UI. Si necesitas conciliación **en segundos para Pago Móvil venezolano**, evalúa también VEX Pay, Pabilo, ViPPO o Cachicamo (documentación pública con tarifa por operación). Ver `COMPARATIVA_PAGOS_VE.md`.

## Arranque local

```bash
# 1) Base de datos
# Copia supabase/schema.sql en el SQL Editor de Supabase y ejecútalo.

# 2) Variables de la Edge Function verify-payment
# PAYMENT_PROVIDER=mock | veripay
# PAYMENT_WEBHOOK_SECRET=...
# VERIPAY_VERIFY_URL=... (solo Enterprise)
# VERIPAY_API_KEY=... (nunca en la app)

# 3) App Android nativa (Linux, sin sudo)
export JAVA_HOME="$HOME/.local/share/venrapido/jdk17"
export PATH="$JAVA_HOME/bin:$HOME/.local/bin:$PATH"

# SDK (una vez). La CLI instala platform-tools, platform 36, build-tools, emulator
# y la system image x86_64 en $HOME/Android/Sdk.
android sdk install platform-tools platforms/android-36 build-tools/36.0.0 emulator \
  system-images/android-36/google_apis/x86_64

# Compilar APK debug
cd android
./gradlew assembleDebug
# Resultado: android/app/build/outputs/apk/debug/app-debug.apk

# Ejecutar en emulator o dispositivo conectado
adb install -r app/build/outputs/apk/debug/app-debug.apk
# o, desde la raíz:
android run
```

### Flujo de demostración

1. En login, escribe un móvil venezolano válido (por ejemplo `0414 123 4567`) y pulsa **Enviar código OTP**.
2. Usa el código `428163` y elige **Pasajero** o **Mototaxista**. En `release` el código demo no existe: el OTP se valida contra el backend cuando se conecte.
3. Completa el perfil con el asistente por pasos y tarjetas: **Datos** (personales, cédula, teléfonos principal/externo, correo y dirección), **Fotos** (perfil y ambas caras de la cédula) y **Revisar**. Si elegiste **Mototaxista**, hay pasos adicionales de **Moto** (placa, marca, modelo, color, año y 4 fotos: frente, posterior, placa e interior), **Licencia** (número, grado, vencimiento, foto, póliza y revisión técnica) y **Cobro** (RIF, banco y cuenta). Cada paso valida antes de avanzar y el último muestra el resumen antes de guardar. Las imágenes se eligen desde la galería y se guardan solo en el dispositivo durante la demo. El titular ve y edita todas sus cargas; cuando un cliente abre un perfil ajeno (por ejemplo, el pasajero ve al conductor), solo se muestran los documentos: cédula por delante y reverso, más la licencia de conducir en el caso de los conductores.
4. Pasajero: revisa la tarifa en **USD** y su equivalente con la tasa **BCV** vigente (10 min) → pedir moto → simular aceptación → simular llegada. En el tracking pulsa **Ver datos** para abrir el perfil completo del conductor (fotos, cédula, placa, modelo, licencias y datos de cobro).
5. Pago: elige **Pago Móvil**, **Transferencia** o **Efectivo**. Para los dos primeros usa una referencia de **8 dígitos** (por ejemplo `12345678`); en efectivo se confirma el cobro sin referencia. El monto a pagar siempre se calcula en Bs con la tasa BCV de la carrera.
6. Al conciliar, se abre **automáticamente el comprobante** con desglose en USD y su equivalente BCV (tarifa, propina, comisión 15 %, neto del conductor, tasa y referencia). Desde ahí puedes **Calificar viaje** o volver al pago.
7. En el tracking puedes probar **SOS** y **Compartir viaje**; el estado del pago se muestra en la misma pantalla.
8. Mototaxista: simular carrera entrante → aceptar → finalizar → revisar ganancias netas en USD y Bs y documentos. Desde **Mi billetera · Reclamar pago** consultas el saldo acumulado y al final del día pulsas **Reclamar pago de hoy**: se genera un reclamo con referencia, estado `Solicitado` y destino el método de cobro del perfil; **Simular abono recibido** cierra el reclamo como `Pagado`. Desde **Mi perfil y vehículo** puedes ver o editar todos tus datos.

### Tarifas y tasa BCV

La tarifa se fija en dólares con una regla simple: **mínimo US$ 1,20 hasta 5 km** y, a partir del sexto kilómetro, **US$ 0,20 por cada km iniciado** (5,1 km ya suma US$ 0,20). En **Ajustar destino y tarifa** puedes subir o bajar la distancia de 0,5 km en 0,5 km y ver el desglose en vivo; el mismo valor viaja al conductor, al cobro y al comprobante. `fareUsd` nunca se recalcula al alza con el tipo de cambio. El importe cobrado al pasajero es `fareUsd × tasaBCV`, usando la instantánea del Banco Central de Venezuela tomada al cotizar. Si la tasa vence o se mueve más de 3 %, la app bloquea la acción y ofrece **Actualizar tasa BCV**. Ganancias, comisiones y comprobantes muestran primero el valor en USD y entre paréntesis el equivalente en Bs.

### Billetera y cierre del día

La app mantiene una billetera interna: cada pago conciliado acredita al conductor el neto (tarifa USD − comisión 15 %) con la instantánea BCV de la carrera. El saldo se muestra primero en USD y después en Bs. Al final del día el conductor reclama una sola vez; el reclamo queda `Solicitado` hasta que el operador confirma el abono al método de cobro registrado en su perfil (Pago Móvil o transferencia), y entonces pasa a `Pagado`. En la demo el ciclo es local (`DriverWallet.claim` / `markPaid`); en producción `supabase/schema.sql` incluye `driver_wallets` y `payout_claims` con RLS y referencia idempotente, y el reclamo debe ejecutarse en una Edge Function con firma del operador, nunca desde el cliente.

### Perfiles y verificación

Ambas partes completan su perfil antes de entrar al inicio. El perfil del mototaxista exige placa y datos del vehículo, 4 fotos del vehículo, foto de la licencia y datos bancarios; el del pasajero exige foto personal y ambas caras de la cédula. Durante la carrera, el pasajero puede abrir **Ver datos** y consultar el perfil completo del conductor, y el conductor puede consultar el del pasajero. En la demo las fotos se cargan desde la galería y solo viven en memoria; la implementación real debe subirlas a almacenamiento firmado y aplicar retención/consentimiento antes de exponer datos sensibles.

El mapa, el OTP, la conciliación, el comprobante, la billetera y los reclamos son mocks locales; no se envían datos ni se necesitan credenciales. La UI usa verde y blanco con **modo claro/oscuro conmutable** (el interruptor se guarda en preferencias), superficies tipo vidrio y acentos neón en modo oscuro; no depende de APIs para verse completa.

## Costos (según documentación pública consultada)

| Servicio | Costo |
|---|---|
| Google Maps SDK móvil | Ilimitado y gratis |
| Geocoding / Routes Essentials / Autocomplete | 10.000 eventos gratis/mes por SKU; luego ~US$ 5, US$ 5 y US$ 2,83 por 1.000 |
| Firebase Cloud Messaging | Gratis e ilimitado para notificaciones estándar |
| Supabase + PostGIS | Plan free para empezar; PostGIS sin costo adicional |
| Google Play Console | US$ 25, pago único |
| Veripay | Desde S/ 81/mes (Starter); API Enterprise a cotizar |
| OTP | WhatsApp Business o proveedor SMS local, variable |

## Próximos pasos

1. Confirmar proveedor de pagos venezolano y pedir sandbox + documento de firma de webhook.
2. Ejecutar `schema.sql` y probar `nearby_drivers` con datos semilla.
3. Configurar FCM (service account) y permisos `POST_NOTIFICATIONS` en Android 13+.
4. Añadir foreground service para la ubicación del conductor en background.
5. Sustituir la tasa demo por el endpoint real del BCV (o fuente oficial autorizada) y definir la regla de recotización.
