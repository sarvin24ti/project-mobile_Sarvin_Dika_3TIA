alter table mobile.fit_profil alter column gender drop not null;
notify pgrst, 'reload schema';
