-- SQL Editor Supabase. Ganti alamat di bawah dengan email akun uji.
-- Hanya membaca data, tidak mengubah tabel.
with akun as (
  select id, email, email_confirmed_at from auth.users
  where lower(email) = lower('ganti@email.test')
)
select a.email, a.email_confirmed_at is not null as terkonfirmasi,
       p.nama, p.menit, p.pengingat, p.jam_pengingat,
       m.hari, m.satu, m.dua, m.tiga,
       50 * (m.satu::int + m.dua::int + m.tiga::int) as xp_misi,
       (select count(*) from mobile.fit_custom c where c.owner_id=a.id) as gerakan_kustom,
       (select count(*) from mobile.fit_riwayat r where r.owner_id=a.id and selesai) as latihan_selesai,
       (select coalesce(sum(xp),0) from mobile.fit_riwayat r where r.owner_id=a.id and selesai) as xp_latihan
from akun a left join mobile.fit_profil p on p.owner_id=a.id
left join mobile.fit_misi m on m.owner_id=a.id
order by m.hari desc;
