-- Jalankan sekali di SQL Editor. Konflik nama membatalkan seluruh transaksi.
begin;
create schema if not exists mobile;
grant usage on schema mobile to authenticated;
create table mobile.fit_profil (
  owner_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  nama text not null check (length(trim(nama)) > 0),
  gender text check (gender in ('Pria','Wanita')),
  target int not null check (target >= 0),
  menit int not null check (menit >= 0),
  pengingat boolean not null,
  jam_pengingat time(0) without time zone not null default time '07:00' check (jam_pengingat < time '24:00'),
  primary key (owner_id)
);
alter table mobile.fit_profil enable row level security;
revoke all on mobile.fit_profil from public, anon, authenticated;
grant select, insert, update, delete on mobile.fit_profil to authenticated;
create policy milik_sendiri on mobile.fit_profil for all to authenticated
  using (owner_id = (select auth.uid())) with check (owner_id = (select auth.uid()));


create table mobile.fit_misi (
  owner_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  hari date not null,
  satu boolean not null, dua boolean not null, tiga boolean not null,
  primary key (owner_id,hari)
);
alter table mobile.fit_misi enable row level security;
revoke all on mobile.fit_misi from public, anon, authenticated;
grant select, insert, update, delete on mobile.fit_misi to authenticated;
create policy milik_sendiri on mobile.fit_misi for all to authenticated
  using (owner_id = (select auth.uid())) with check (owner_id = (select auth.uid()));


create table mobile.fit_custom (
  owner_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  id bigint generated always as identity primary key,
  nama_gerakan text not null, kategori text not null,
  detail_latihan text not null, xp text not null,
  created_at timestamptz default now()
);
alter table mobile.fit_custom enable row level security;
revoke all on mobile.fit_custom from public, anon, authenticated;
grant select, insert, update, delete on mobile.fit_custom to authenticated;
create policy milik_sendiri on mobile.fit_custom for all to authenticated
  using (owner_id = (select auth.uid())) with check (owner_id = (select auth.uid()));
create index fit_custom_owner on mobile.fit_custom(owner_id,id desc);

create table mobile.fit_riwayat (
  owner_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  id int generated always as identity primary key,
  nama text not null, waktu text not null,
  "durasiDetik" int not null check ("durasiDetik" > 0),
  gambar text not null, xp int not null check (xp = 50),
  selesai boolean not null
);
alter table mobile.fit_riwayat enable row level security;
revoke all on mobile.fit_riwayat from public, anon, authenticated;
grant select, insert, update, delete on mobile.fit_riwayat to authenticated;
create policy milik_sendiri on mobile.fit_riwayat for all to authenticated
  using (owner_id = (select auth.uid())) with check (owner_id = (select auth.uid()));
create index fit_riwayat_owner on mobile.fit_riwayat(owner_id,id desc);
commit;
