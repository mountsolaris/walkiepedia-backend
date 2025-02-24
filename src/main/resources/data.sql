INSERT INTO Users (username, email, password, User_Role, enabled)
VALUES ('admin', 'admin@mail.de', '$2a$10$YliZcWB.fWtqtR0D9rqy4eevkDu8lOoECvq..r9eVEaA0ARZKfXDa', 'ADMIN', true);
INSERT INTO Users (username, email, password, User_Role, enabled)
VALUES ('hugo', 'hugo@mail.hugo', '$2a$12$ebg3wwcmCahQ7QBvfGxYLO9ya2ys8CW0FU5pXrnYB3ipxHGw6G83C', 'USER', true);
INSERT INTO Users (username, email, password, User_Role, enabled)
VALUES ('joe', 'joe@mail.joe', '$2a$12$2uEGeFxYQpZg2qHIRDXHtuLBfALBy4S7WoUJnI2RRi1QbUywtjzwi', 'USER', true);
INSERT INTO Poi (latitude, longitude, title, body, url)
VALUES (48.18487979280497, 16.421012727226096, 'CodersBay', 'Die Coders.Bay Vienna ist wunderschön',
        'https://www.codersbay.wien');