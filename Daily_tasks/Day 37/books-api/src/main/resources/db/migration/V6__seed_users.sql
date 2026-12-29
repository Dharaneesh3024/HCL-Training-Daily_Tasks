INSERT INTO app_users (username, password_hash, enabled, member_id) VALUES
('admin', '$2a$10$HPCf8HAMYL8.jWiTbYdedOZWbkdY6TSCMb.IWlKFO6PAteLw9j1CW', TRUE, NULL),
('asha', '$2a$10$1g7CLkJA2gDQK0GI5fLsBO7MaZOgNdTcVjsbEVAJYt2otTTAMBJou', TRUE, 1),
('ravi', '$2a$10$uBGq5af6981YDN1wvSDpseBmEnRl.tFh405aFgrMlPMCgdrT3cQZy', TRUE, 2);

INSERT INTO user_roles (user_id, role)
SELECT id, 'ADMIN' FROM app_users WHERE username = 'admin';

INSERT INTO user_roles (user_id, role)
SELECT id, 'USER' FROM app_users WHERE username IN ('asha', 'ravi');
