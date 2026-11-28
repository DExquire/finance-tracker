-- Default accounts for the postgres profile. Passwords are BCrypt-hashed via pgcrypto's
-- blowfish (bf) salt, producing $2a$ hashes that Spring Security's BCryptPasswordEncoder verifies.
-- Demo credentials:  admin / admin123 (ADMIN),  user / user123 (USER).
create extension if not exists pgcrypto;

insert into app_users (username, password, role) values
    ('admin', crypt('admin123', gen_salt('bf', 10)), 'ADMIN'),
    ('user',  crypt('user123',  gen_salt('bf', 10)), 'USER');
