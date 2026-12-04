create table scene_feature (
    location_code varchar(64)   not null references location (code),
    feature       varchar(16)   not null check (feature in ('SHOP', 'WORKBENCH', 'DUNGEON')),
    x             numeric(5, 2) not null check (x between 0 and 100),
    y             numeric(5, 2) not null check (y between 0 and 100),
    primary key (location_code, feature)
);

insert into scene_feature (location_code, feature, x, y) values
    ('CHEEMS_DOGHOUSE', 'SHOP',      18, 46),
    ('CHEEMS_DOGHOUSE', 'WORKBENCH', 18, 74),
    ('ECHO_CAVE',       'DUNGEON',   24, 33);
