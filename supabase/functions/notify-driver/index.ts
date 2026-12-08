import { cert, getApp, getApps, initializeApp } from 'npm:firebase-admin@12';

const json = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json' } });

Deno.serve(async (req) => {
  if (req.method !== 'POST') return json({ error: 'method not allowed' }, 405);
  const { token, rideId, fareVes, origin, destination } = await req.json();
  if (!token || !rideId) return json({ error: 'token and rideId required' }, 400);

  const serviceAccount = JSON.parse(Deno.env.get('FIREBASE_SERVICE_ACCOUNT') ?? 'null');
  if (!serviceAccount) return json({ error: 'FIREBASE_SERVICE_ACCOUNT not configured' }, 500);

  const app = getApps().length ? getApp() : initializeApp({ credential: cert(serviceAccount) });
  try {
    const messageId = await app.messaging().send({
      token,
      notification: {
        title: 'Nueva carrera · Bs ' + fareVes,
        body: origin + ' → ' + destination,
      },
      // data viaja aunque el telefono este bloqueado; la app decide que pantalla abrir.
      data: { rideId, type: 'new_ride', click_action: 'FLUTTER_NOTIFICATION_CLICK' },
      android: { priority: 'high' },
      apns: { payload: { aps: { sound: 'default', badge: 1, 'content-available': 1 } } },
    });
    return json({ messageId });
  } catch (error) {
    return json({ error: String(error) }, 502);
  }
});
