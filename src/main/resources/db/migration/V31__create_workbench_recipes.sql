insert into item (code, name, description, slot, rarity, bonus_max_hp, bonus_attack, bonus_defense, sell_value) values
    ('SPIKY_STICK',       'Spiky Stick',       'Looks simple. Still bonks. Much spike, very stick.',                     'WEAPON', 'RARE',       0, 4, 1,  20),
    ('FLUFFY_STICK',      'Fluffy Stick',      'Much soft. Very bonk. Enemies die of cuteness.',                         'WEAPON', 'RARE',      10, 3, 0,  20),
    ('SUCH_WOW_NECKLACE', 'Such Wow Necklace', 'Three crystals, one pendant, all the wow.',                              'NECK',   'LEGENDARY', 20, 5, 3, 250);

alter table location add column workbench boolean not null default false;

update location set workbench = true where code = 'CHEEMS_DOGHOUSE';

create table recipe (
    item_code varchar(64) primary key references item (code),
    position  integer     not null unique
);

create table recipe_ingredient (
    recipe_code varchar(64) not null references recipe (item_code),
    item_code   varchar(64) not null references item (code),
    quantity    integer     not null check (quantity > 0),
    position    integer     not null,
    primary key (recipe_code, item_code),
    unique (recipe_code, position),
    check (recipe_code <> item_code)
);

insert into recipe (item_code, position) values
    ('SPIKY_STICK',       1),
    ('FLUFFY_STICK',      2),
    ('SUCH_WOW_NECKLACE', 3);

insert into recipe_ingredient (recipe_code, item_code, quantity, position) values
    ('SPIKY_STICK',       'VERY_STICK',     1, 1),
    ('SPIKY_STICK',       'SPIKY_COLLAR',   1, 2),
    ('FLUFFY_STICK',      'VERY_STICK',     1, 2),
    ('FLUFFY_STICK',      'DOGE_FUR',       3, 1),
    ('SUCH_WOW_NECKLACE', 'RED_CRYSTAL',    1, 1),
    ('SUCH_WOW_NECKLACE', 'BLUE_CRYSTAL',   1, 2),
    ('SUCH_WOW_NECKLACE', 'GREEN_CRYSTAL',  1, 3),
    ('SUCH_WOW_NECKLACE', 'GOLDEN_PENDANT', 1, 4);
