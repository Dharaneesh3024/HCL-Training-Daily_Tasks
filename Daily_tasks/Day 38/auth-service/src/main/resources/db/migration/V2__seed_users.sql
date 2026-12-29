INSERT INTO app_users (username, password_hash, enabled, customer_id) VALUES
('admin', '$2a$10$HPCf8HAMYL8.jWiTbYdedOZWbkdY6TSCMb.IWlKFO6PAteLw9j1CW', TRUE, NULL),
('staff', '$2a$10$INU2X2FCxNuHop..poUsLeFborr9sUI8p/udJIWNKQT7nmekcFYY6', TRUE, NULL),
('arun', '$2a$10$GP15Q0RJukCpg62ZAeoiCupW6kCBoTDvU4qolg8nd9vDcYEKurTUC', TRUE, 1),
('divya', '$2a$10$M0RPvR.WNaO0CnxR45j.huqgPqDbZmHLfJcAo0mbRJ6b2pF5lfGRy', TRUE, 2);

INSERT INTO user_roles (user_id, role)
SELECT id, 'ADMIN' FROM app_users WHERE username = 'admin';

INSERT INTO user_roles (user_id, role)
SELECT id, 'STAFF' FROM app_users WHERE username = 'staff';

INSERT INTO user_roles (user_id, role)
SELECT id, 'CUSTOMER' FROM app_users WHERE username IN ('arun', 'divya');
