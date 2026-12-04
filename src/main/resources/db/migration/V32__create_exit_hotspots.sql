create table exit_hotspot (
    location_code varchar(64)  not null,
    direction     varchar(16)  not null,
    x             numeric(5, 2) not null check (x between 0 and 100),
    y             numeric(5, 2) not null check (y between 0 and 100),
    primary key (location_code, direction),
    foreign key (location_code, direction) references location_exit (location_code, direction)
);

insert into exit_hotspot (location_code, direction, x, y) values
    ('CHEEMS_DOGHOUSE', 'NORTH', 50, 32),
    ('CHEEMS_DOGHOUSE', 'EAST',  88, 52),
    ('WOW_FOREST',      'NORTH', 50, 34),
    ('WOW_FOREST',      'SOUTH', 50, 90),
    ('WOW_FOREST',      'WEST',  10, 48),
    ('KARENS_BASEMENT', 'WEST',  12, 42),
    ('MUCH_SWAMP',      'EAST',  88, 48),
    ('MUCH_SWAMP',      'WEST',  10, 42),
    ('BUFF_DOGE_TOWER', 'SOUTH', 50, 90),
    ('BONK_PASS',       'NORTH', 50, 34),
    ('BONK_PASS',       'EAST',  89, 50),
    ('BONK_PASS',       'WEST',  11, 44),
    ('ECHO_CAVE',       'EAST',  87, 56),
    ('BONK_PEAK',       'SOUTH', 50, 90);
