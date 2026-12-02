insert into enemy (code, name, max_hp, attack, defense, exp_reward, loot_chance, gold_min, gold_max, solo) values
    ('GOLD_DIGGER_DOGE', 'Gold Digger Doge', 130, 16, 5, 140, 0.0, 70, 110, true);

insert into enemy_skill (enemy_code, phase, skill, weight) values
    ('GOLD_DIGGER_DOGE', 1, 'BONK',         2),
    ('GOLD_DIGGER_DOGE', 1, 'BONKING_SPIN', 1),
    ('GOLD_DIGGER_DOGE', 1, 'BITE',         1);

create table dungeon (
    code           varchar(64)  primary key,
    name           varchar(128) not null,
    description    text         not null,
    entrance_code  varchar(64)  not null references location (code),
    required_level integer      not null check (required_level >= 1),
    layers         integer      not null check (layers >= 3),
    min_width      integer      not null check (min_width >= 1),
    max_width      integer      not null,
    boss_code      varchar(64)  not null references enemy (code),
    check (max_width >= min_width)
);

create table dungeon_room_type (
    dungeon_code varchar(64) not null references dungeon (code),
    room_type    varchar(16) not null check (room_type in ('FIGHT', 'ELITE', 'TREASURE', 'REST')),
    weight       integer     not null check (weight > 0),
    primary key (dungeon_code, room_type)
);

create table dungeon_enemy (
    dungeon_code varchar(64) not null references dungeon (code),
    enemy_code   varchar(64) not null references enemy (code),
    weight       integer     not null check (weight > 0),
    primary key (dungeon_code, enemy_code)
);

insert into dungeon (code, name, description, entrance_code, required_level, layers, min_width, max_width, boss_code) values
    ('BONK_MINES', 'Bonk Mines',
     'Old tunnels under Echo Cave. Every run digs them differently. Something deep down hoards all the gold.',
     'ECHO_CAVE', 4, 6, 2, 3, 'GOLD_DIGGER_DOGE');

insert into dungeon_room_type (dungeon_code, room_type, weight) values
    ('BONK_MINES', 'FIGHT',    5),
    ('BONK_MINES', 'ELITE',    2),
    ('BONK_MINES', 'TREASURE', 2),
    ('BONK_MINES', 'REST',     1);

insert into dungeon_enemy (dungeon_code, enemy_code, weight) values
    ('BONK_MINES', 'CAVE_BAT_SHIBE',     3),
    ('BONK_MINES', 'MOUNTAIN_GOAT_DOGE', 2);
