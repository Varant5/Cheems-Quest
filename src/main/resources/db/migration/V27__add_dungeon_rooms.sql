alter table encounter add column dungeon_run_id uuid references dungeon_run (id);

alter table encounter add column power_percent integer not null default 100 check (power_percent > 0);

alter table dungeon add column treasure_gold_min integer not null default 0 check (treasure_gold_min >= 0);

alter table dungeon add column treasure_gold_max integer not null default 0;

alter table dungeon add constraint dungeon_treasure_gold_range check (treasure_gold_max >= treasure_gold_min);

create table dungeon_treasure (
    dungeon_code varchar(64) not null references dungeon (code),
    item_code    varchar(64) not null references item (code),
    weight       integer     not null check (weight > 0),
    primary key (dungeon_code, item_code)
);

update dungeon set treasure_gold_min = 15, treasure_gold_max = 35 where code = 'BONK_MINES';

insert into dungeon_treasure (dungeon_code, item_code, weight) values
    ('BONK_MINES', 'CHEEMSBURGER',      4),
    ('BONK_MINES', 'HEADLAMP_HAT',      2),
    ('BONK_MINES', 'BAT_FANG_NECKLACE', 2),
    ('BONK_MINES', 'LUCKY_DICE',        2),
    ('BONK_MINES', 'SPIKY_COLLAR',      1);
