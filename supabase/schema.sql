-- VenRapido · esquema Supabase + PostGIS
-- Ejecutar en SQL Editor (o `supabase db push`).

create extension if not exists postgis;
create extension if not exists pgcrypto;

create type public.ride_status as enum ('requested','matched','in_progress','completed','cancelled');
create type public.payment_status as enum ('pending','verified','review','rejected');

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  role text not null check (role in ('passenger','driver','admin')),
  phone text not null unique,
  full_name text not null default '',
  created_at timestamptz not null default now()
);

-- Ubicacion de conductores. geography(Point,4326) + GIST -> consultas de radio en ms.
create table if not exists public.driver_locations (
  driver_id uuid primary key references public.profiles(id) on delete cascade,
  location geography(Point,4326) not null,
  accuracy_m float,
  updated_at timestamptz not null default now()
);
create index if not exists driver_locations_gix on public.driver_locations using gist (location);

create table if not exists public.rides (
  id text primary key,
  passenger_id uuid references public.profiles(id),
  driver_id uuid references public.profiles(id),
  origin geography(Point,4326) not null,
  destination geography(Point,4326) not null,
  origin_label text,
  destination_label text,
  distance_km numeric(8,2),
  duration_min integer,
  -- La tarifa se fija en USD; fare_ves se deriva con rate_ves al cotizar.
  fare_usd numeric(12,2) not null,
  fare_ves numeric(12,2) not null,
  rate_ves numeric(12,4) not null,
  status public.ride_status not null default 'requested',
  idempotency_key text unique,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index if not exists rides_passenger_idx on public.rides (passenger_id, created_at desc);
create index if not exists rides_driver_idx on public.rides (driver_id, created_at desc);

create table if not exists public.ride_events (
  id bigint generated always as identity primary key,
  ride_id text not null references public.rides(id) on delete cascade,
  kind text not null,
  payload jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now()
);

create table if not exists public.payments (
  id uuid primary key default gen_random_uuid(),
  ride_id text not null references public.rides(id) on delete cascade,
  provider text not null default 'mock',
  reference text not null,
  provider_reference text,
  -- El cobro es en Bs; amount_usd es la tarifa USD equivalente de la carrera.
  amount_usd numeric(12,2),
  amount_ves numeric(12,2) not null,
  status public.payment_status not null default 'pending',
  signature_valid boolean not null default false,
  raw jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now(),
  unique (ride_id, reference)
);

-- Billetera interna: cada carrera conciliada acredita el neto del conductor.
-- El saldo se reclama una vez al final del día; el abono lo confirma el backend.
create table if not exists public.driver_wallets (
  driver_id uuid primary key references public.profiles(id) on delete cascade,
  balance_usd numeric(12,2) not null default 0,
  updated_at timestamptz not null default now()
);

create type public.payout_status as enum ('pending','paid');

create table if not exists public.payout_claims (
  id uuid primary key default gen_random_uuid(),
  driver_id uuid not null references public.profiles(id) on delete cascade,
  reference text not null unique,
  amount_usd numeric(12,2) not null,
  rate_ves numeric(12,4) not null,
  method text not null,
  status public.payout_status not null default 'pending',
  created_at timestamptz not null default now()
);
create index if not exists payout_claims_driver_idx on public.payout_claims (driver_id, created_at desc);

-- Buscar conductores activos en un radio. Fuente: Edge Function match-driver, nunca la app.
create or replace function public.nearby_drivers(
  lon double precision,
  lat double precision,
  radius_m integer default 2000
)
returns table (driver_id uuid, distance_m double precision, updated_at timestamptz)
language sql stable
set search_path = public
as $$
  with point as (
    select st_setsrid(st_makepoint(lon, lat), 4326)::geography as g
  )
  select d.driver_id,
         st_distance(d.location, p.g) as distance_m,
         d.updated_at
  from public.driver_locations d, point p
  where st_dwithin(d.location, p.g, radius_m)
    and d.updated_at > now() - interval '2 minutes'
  order by d.location <-> p.g
  limit 20;
$$;

alter table public.profiles enable row level security;
alter table public.driver_locations enable row level security;
alter table public.rides enable row level security;
alter table public.ride_events enable row level security;
alter table public.payments enable row level security;
alter table public.driver_wallets enable row level security;
alter table public.payout_claims enable row level security;

create policy "perfil propio" on public.profiles for select using (auth.uid() = id);
create policy "actualizar perfil propio" on public.profiles for update using (auth.uid() = id);
create policy "conductor escribe su ubicacion" on public.driver_locations for all
  using (auth.uid() = driver_id) with check (auth.uid() = driver_id);
create policy "ver carreras propias" on public.rides for select
  using (auth.uid() = passenger_id or auth.uid() = driver_id);
create policy "ver eventos de mis carreras" on public.ride_events for select
  using (exists (select 1 from public.rides r where r.id = ride_id
    and (r.passenger_id = auth.uid() or r.driver_id = auth.uid())));
create policy "ver pagos de mis carreras" on public.payments for select
  using (exists (select 1 from public.rides r where r.id = ride_id
    and (r.passenger_id = auth.uid() or r.driver_id = auth.uid())));
create policy "ver mi billetera" on public.driver_wallets for select
  using (auth.uid() = driver_id);
create policy "ver mis reclamos" on public.payout_claims for select
  using (auth.uid() = driver_id);
create policy "crear mis reclamos" on public.payout_claims for insert
  with check (auth.uid() = driver_id);

-- Realtime para que el conductor vea la carrera al instante (FCM cubre background).
alter publication supabase_realtime add table public.rides;
