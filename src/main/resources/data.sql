insert into users (first_name, last_name, email, password, role)
values
    ('Aydin', 'Admin', 'admin@example.test', '$2b$10$XT/MAIpalbXRZKvpWqb7XOeMBTovGITVBVpwQB2ulLbQ1d.NZV/WW', 'ADMIN'),
    ('Ana', 'Aliyeva', 'ana@example.test', '$2b$10$47U9rQilu4q0qMvw7k360.b/tvyG0cxIpxOMBCNEtC7CugdS9GZLu', 'USER'),
    ('Kamran', 'Mammadov', 'kamran@example.test', '$2b$10$kHYLskNkcB0cc7j4ACNQK.jMMzaa91dYzWj7Ga1ZWEYwO3TF3VCVi', 'USER'),
    ('Leyla', 'Hasanova', 'leyla@example.test', '$2b$10$R1fBC/TPr9/Ra0usSgHqKuwIx1Z97Ig6XNedKhiyKUbHqeGSfOdH2', 'USER'),
    ('Nigar', 'Guliyeva', 'nigar@example.test', '$2b$10$Cyoa5I/mEc49v/.TnW1zx.xyaKt4nnURokttOdOQUjVOypMqnDJjG', 'USER')
on conflict (email) do nothing;

insert into accounts (account_number, currency, balance, status, user_id)
select seed.account_number, seed.currency, seed.balance, seed.status, users.id
from (
    values
        ('AZ0000000000000001', 'AZN', 1200.50, 'ACTIVE', 'ana@example.test'),
        ('AZ0000000000000002', 'AZN', 400.00, 'BLOCKED', 'ana@example.test'),
        ('AZ0000000000000003', 'USD', 300.00, 'ACTIVE', 'admin@example.test'),
        ('AZ0000000000000004', 'USD', 240.25, 'ACTIVE', 'ana@example.test'),
        ('AZ0000000000000005', 'EUR', 150.00, 'ACTIVE', 'kamran@example.test'),
        ('AZ0000000000000006', 'AZN', 0.00, 'CLOSED', 'leyla@example.test'),
        ('AZ0000000000000007', 'USD', 550.00, 'ACTIVE', 'nigar@example.test'),
        ('AZ0000000000000008', 'AZN', 80.00, 'ACTIVE', 'kamran@example.test')
) as seed(account_number, currency, balance, status, email)
join users on users.email = seed.email
on conflict (account_number) do nothing;
