INSERT INTO Users (username, email, password, User_Role, enabled)
VALUES ('admin', 'admin@mail.de', '$2a$10$YliZcWB.fWtqtR0D9rqy4eevkDu8lOoECvq..r9eVEaA0ARZKfXDa', 'ADMIN', true);
INSERT INTO Users (username, email, password, User_Role, enabled)
VALUES ('hugo', 'hugo@mail.hugo', '$2a$12$ebg3wwcmCahQ7QBvfGxYLO9ya2ys8CW0FU5pXrnYB3ipxHGw6G83C', 'USER', true);
INSERT INTO Users (username, email, password, User_Role, enabled)
VALUES ('joe', 'joe@mail.joe', '$2a$12$2uEGeFxYQpZg2qHIRDXHtuLBfALBy4S7WoUJnI2RRi1QbUywtjzwi', 'USER', true);
INSERT INTO Poi (latitude, longitude, title, body, url)
VALUES (48.18487979280497, 16.421012727226096, 'CodersBay', 'Die Coders.Bay Vienna ist wunderschön',
        'https://www.codersbay.wien');
INSERT INTO Poi (latitude, longitude, title, body, url)
VALUES (48.0, 16.0, 'Ort der ganzen Zahlen', 'Kurze Koordinaten sind wunderschön.',
        'https://www.stadt.wien');
INSERT INTO Poi (latitude, longitude, title, body, url)
VALUES (48.186427, 16.421708, 'Evangelisches Gymnasium und Werkschulheim', 'Das Evangelische Gymnasium Wien ist eine private allgemeinbildende höhere Schule in Simmering, dem 11. Wiener Gemeindebezirk; zugleich hat es noch einen speziellen Ausbildungszweig, das Werkschulheim.',
        'https://www.stadt.wien');

INSERT INTO checkin
Values(null, 3, 2, true, '2025-03-05', '2025-03-05', '2025-03-05', '');
insert into checkin
Values(null, 3, 3, true, '2025-03-05', '2025-03-05', '2025-03-05', '');

--
-- INSERT INTO Users (username, email, password, user_Role, enabled, status)
-- VALUES
--     ('max_muster', 'max.muster@example.com', 'hashedpassword123', 'USER', true, 'ACTIVE'),
--     ('admin_julia', 'julia.admin@example.com', 'securepass456', 'ADMIN', true, 'ACTIVE'),
--     ('dev_peter', 'peter.dev@example.com', 'devpass789', 'USER', true, 'ACTIVE');

