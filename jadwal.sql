alter table mobile.fit_profil add column jam_pengingat time(0) without time zone not null default time '07:00' check (jam_pengingat < time '24:00');
notify pgrst, 'reload schema';
