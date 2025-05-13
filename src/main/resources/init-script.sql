INSERT IGNORE INTO roles (id, authority) VALUES (1, 'ROLE_CUSTOMER');
INSERT IGNORE INTO roles (id, authority) VALUES (2, 'ROLE_SELLER');
INSERT IGNORE INTO roles (id, authority) VALUES (3, 'ROLE_ADMIN');

INSERT IGNORE INTO admin (id, role_id, email, password, first_name, last_name, is_deleted, is_active, is_expired, is_locked, invalid_attempt_count, password_update_date)
VALUES (1, 3, 'shashank.pandey-admin@tothenew.com', '$2a$10$Q7Q5pVUNwe37ssA4hlE7reTKT.bl9f9PQIIHDEalUg3asB1GtpRxi', 'Admin', 'User', false, true, false, false, 0, NOW());

