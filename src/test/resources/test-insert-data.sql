/* INSERT Users */
INSERT INTO users (username, hashed_password, role)
VALUES  ('user',  '$2a$10$NkufUPF3V8dEPSZeo1fzHe9ScBu.LOay9S3N32M84yuUM2OJYEJ/.', 'ROLE_USER'),
        ('admin', '$2a$10$lfQi9jSfhZZhfS6/Kyzv3u3418IgnWXWDQDk7IbcwlCFPgxg9Iud2', 'ROLE_ADMIN');

/* INSERT Profiles */
INSERT INTO profiles (user_id, first_name, last_name, phone, email, address, city, state, zip)
VALUES  (1, 'Joe',  'Joesephus', '800-555-1234', 'joejoesephus@email.com', '789 Oak Avenue',  'Dallas', 'TX', '75051'),
        (2, 'Adam', 'Admamson',  '800-555-1212', 'aaadamson@email.com',   '456 Elm Street',  'Dallas', 'TX', '75052');

/* INSERT Categories */
INSERT INTO categories (name, description)
VALUES  ('Vinyl Records',     'Discover classic and modern albums on vinyl format.'),
        ('CDs',               'Browse our extensive collection of compact discs.'),
        ('Music Accessories', 'Everything you need for your music setup and collection.');

/* INSERT Products */
INSERT INTO products (name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES  ('The Beatles - Abbey Road Vinyl',   29.99, 1, 'Classic Beatles album remastered on 180-gram vinyl.',   'abbey-road-vinyl.jpg',   50, 1, 'Rock'),
        ('Fleetwood Mac - Rumours Vinyl',    31.99, 1, 'Best-selling album with hits like Go Your Own Way.',    'rumours-vinyl.jpg',      40, 0, 'Rock'),
        ('Miles Davis - Kind of Blue Vinyl', 39.99, 1, 'Essential jazz album on premium vinyl pressing.',       'kind-of-blue-vinyl.jpg', 20, 1, 'Jazz'),
        ('The Beatles - White Album CD',     15.99, 2, 'Double CD remaster of the iconic White Album.',         'white-album-cd.jpg',     60, 0, 'Rock'),
        ('Miles Davis - Kind of Blue CD',    16.99, 2, 'Essential jazz masterpiece and legendary recording.',   'kind-of-blue-cd.jpg',    45, 1, 'Jazz'),
        ('AC/DC - Back in Black CD',         14.99, 2, 'Hard rock classic remastered.',                         'back-in-black-cd.jpg',   50, 0, 'Rock'),
        ('The Cars - Cars CD',               14.99, 2, 'New wave classic with Drive and Just What I Needed.',   'cars-cars-cd.jpg',       35, 0, 'Rock'),
        ('U2 - The Joshua Tree CD',          16.99, 2, 'Irish rock band''s most acclaimed work.',               'joshua-tree-cd.jpg',     35, 1, 'Rock'),
        ('Pearl Jam - Ten CD',               16.99, 2, 'Grunge classic debut album.',                           'ten-cd.jpg',             30, 0, 'Alternative'),
        ('Sony MDR-7506 Headphones',         99.99, 3, 'Professional studio monitor headphones.',               'headphones.jpg',         40, 1, 'Black'),
        ('Vinyl Record Storage Crate',       29.99, 3, 'Wooden crate holds up to 100 LP records.',              'record-crate.jpg',       50, 0, 'Brown'),
        ('Anti-Static Record Cleaning Kit',  24.99, 3, 'Complete kit for maintaining your vinyl collection.',   'cleaning-kit.jpg',       75, 1, 'Blue');
