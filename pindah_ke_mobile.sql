-- Hanya untuk instalasi lama dengan empat tabel fit_* di public.
begin;
set local lock_timeout='5s';
alter table public.fit_profil set schema mobile;
alter table public.fit_misi set schema mobile;
alter table public.fit_custom set schema mobile;
alter table public.fit_riwayat set schema mobile;
notify pgrst, 'reload schema';
commit;
