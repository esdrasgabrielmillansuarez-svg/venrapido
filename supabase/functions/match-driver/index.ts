import { createClient } from 'npm:@supabase/supabase-js@2';

const json = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json' } });

Deno.serve(async (req) => {
  if (req.method !== 'POST') return json({ error: 'method not allowed' }, 405);

  const authorization = req.headers.get('Authorization');
  if (!authorization) return json({ error: 'missing authorization' }, 401);

  const supabase = createClient(
    Deno.env.get('SUPABASE_URL')!,
    Deno.env.get('SUPABASE_SERVICE_ROLE_KEY')!,
    { global: { headers: { Authorization: authorization } } },
  );
  const { data: { user }, error: authError } = await supabase.auth.getUser();
  if (authError || !user) return json({ error: 'invalid session' }, 401);

  const { rideId, lon, lat, radius = 2000 } = await req.json();
  if (!rideId || typeof lon !== 'number' || typeof lat !== 'number') {
    return json({ error: 'rideId, lon and lat are required' }, 400);
  }

  const { data: drivers, error } = await supabase.rpc('nearby_drivers', {
    lon, lat, radius_m: Math.min(Math.max(radius, 500), 5000),
  });
  if (error) return json({ error: error.message }, 500);
  if (!drivers?.length) return json({ matched: false, candidates: 0 });

  const chosen = drivers[0];
  const { error: updateError } = await supabase.from('rides').update({
    driver_id: chosen.driver_id,
    status: 'matched',
    updated_at: new Date().toISOString(),
  }).eq('id', rideId).eq('status', 'requested');
  if (updateError) return json({ error: updateError.message }, 500);

  await supabase.from('ride_events').insert({
    ride_id: rideId,
    kind: 'driver_matched',
    payload: { driverId: chosen.driver_id, distanceM: chosen.distance_m },
  });

  // El push real se envia desde notify-driver (FCM HTTP v1).
  return json({
    matched: true,
    driverId: chosen.driver_id,
    distanceM: Math.round(chosen.distance_m),
    candidates: drivers.length,
  });
});
