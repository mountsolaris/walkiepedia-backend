INSERT INTO Users (username, email, password, User_Role, enabled) VALUES ('admin', 'admin@mail.de', '$2a$10$YliZcWB.fWtqtR0D9rqy4eevkDu8lOoECvq..r9eVEaA0ARZKfXDa', 'ADMIN', true);


INSERT INTO Users (username, email, password, user_Role, enabled, status)
VALUES
    ('max_muster', 'max.muster@example.com', 'hashedpassword123', 'USER', true, 'ACTIVE'),
    ('admin_julia', 'julia.admin@example.com', 'securepass456', 'ADMIN', true, 'ACTIVE'),
    ('dev_peter', 'peter.dev@example.com', 'devpass789', 'USER', true, 'ACTIVE');

