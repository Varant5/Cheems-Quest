alter table item drop constraint item_slot_or_effect;
alter table item add constraint item_slot_or_effect check (slot is null or effect is null);

insert into item (code, name, description, slot, rarity, bonus_max_hp, bonus_attack, bonus_defense, sell_value) values
    ('DOGE_FUR',          'Doge Fur',          'A tuft of very soft fur. Much fluff. Crafting material.',               null,     'COMMON',     0, 0, 0,   3),
    ('RED_CRYSTAL',       'Red Crystal',       'Warm to the touch. Glows angry. Crafting material.',                     null,     'RARE',       0, 0, 0,  15),
    ('BLUE_CRYSTAL',      'Blue Crystal',      'Cold and calm. Hums at night. Crafting material.',                       null,     'RARE',       0, 0, 0,  15),
    ('GREEN_CRYSTAL',     'Green Crystal',     'Smells faintly of grass. Very shiny. Crafting material.',                null,     'RARE',       0, 0, 0,  15),
    ('GOLDEN_PENDANT',    'Golden Pendant',    'An empty golden setting from the deepest hoard. Needs something shiny.', null,     'EPIC',       0, 0, 0,  50);

update enemy set loot_chance = 0.5 where code = 'LIL_DOGE';

insert into enemy_loot (enemy_code, item_code, weight) values
    ('LIL_DOGE',         'DOGE_FUR',       4),
    ('SOGGY_SHIBE',      'DOGE_FUR',       2);

update enemy set loot_chance = 0.5 where code = 'GOLD_DIGGER_DOGE';

insert into enemy_loot (enemy_code, item_code, weight) values
    ('GOLD_DIGGER_DOGE', 'GOLDEN_PENDANT', 1);

alter table dungeon add column material_chance double precision not null default 0
    check (material_chance between 0 and 1);

create table dungeon_material (
    dungeon_code varchar(64) not null references dungeon (code),
    item_code    varchar(64) not null references item (code),
    weight       integer     not null check (weight > 0),
    primary key (dungeon_code, item_code)
);

update dungeon set material_chance = 0.25 where code = 'BONK_MINES';

insert into dungeon_material (dungeon_code, item_code, weight) values
    ('BONK_MINES', 'RED_CRYSTAL',   1),
    ('BONK_MINES', 'BLUE_CRYSTAL',  1),
    ('BONK_MINES', 'GREEN_CRYSTAL', 1);

insert into dungeon_treasure (dungeon_code, item_code, weight) values
    ('BONK_MINES', 'RED_CRYSTAL',   3),
    ('BONK_MINES', 'BLUE_CRYSTAL',  3),
    ('BONK_MINES', 'GREEN_CRYSTAL', 3);
