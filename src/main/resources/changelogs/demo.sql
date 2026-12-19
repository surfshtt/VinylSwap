--liquibase formatted sql

--changeset fk8ght:demo
insert into users (username, password) values
    ('mono', '{bcrypt}$2a$10$A6sUR/.JdZ8my02XfPIr7OFL0JutXg9b69uNNfSkC/t5bcQ1vRz5m'),
    ('stereo', '{bcrypt}$2a$10$A6sUR/.JdZ8my02XfPIr7OFL0JutXg9b69uNNfSkC/t5bcQ1vRz5m'),
    ('echo', '{bcrypt}$2a$10$A6sUR/.JdZ8my02XfPIr7OFL0JutXg9b69uNNfSkC/t5bcQ1vRz5m');

insert into vinyls (artist, title, release_year, genre, grading, cover, owner, listed) values
    ('Grove District', 'Found Objects', 2016, 'HIP_HOP', 'NM', 7, 'mono', true),
    ('Nova Lane', 'Departure', 1991, 'ROCK', 'VG', 2, 'echo', true),
    ('Параллель', 'Звук воды', 1989, 'OTHER', 'VG_PLUS', 0, 'stereo', true),
    ('Marsha Lynn', 'Slow Motion', 2002, 'SOUL', 'VG_PLUS', 1, 'mono', true),
    ('Arno Trio', 'In Between', 1964, 'JAZZ', 'VG', 4, 'echo', true),
    ('North Pier', 'Distant Calls', 2005, 'ROCK', 'NM', 6, 'stereo', true),
    ('June Palms', 'Lemonade', 1986, 'POP', 'VG_PLUS', 3, 'mono', true),
    ('Static Park', 'Frequency', 1999, 'ELECTRONIC', 'NM', 5, 'stereo', true),
    ('Citrus Club', 'Montana', 2010, 'ROCK', 'VG_PLUS', 7, 'echo', true),
    ('Линия 4', 'По касательной', 2021, 'POP', 'M', 6, 'mono', true),
    ('Alma Gray', 'Honey', 1971, 'SOUL', 'VG_PLUS', 5, 'stereo', true),
    ('Beat Cabinet', 'Sidewalks', 1995, 'HIP_HOP', 'NM', 4, 'echo', true),
    ('Signal Theory', 'Orbit', 2017, 'ELECTRONIC', 'NM', 3, 'mono', true),
    ('The Sundials', 'West Coast', 1978, 'ROCK', 'VG_PLUS', 2, 'stereo', true),
    ('Miles Bennett', 'Blue Hour', 1962, 'JAZZ', 'VG', 1, 'echo', true),
    ('Velvet Avenue', 'Sunset Radio', 1983, 'SOUL', 'NM', 0, 'stereo', true);
