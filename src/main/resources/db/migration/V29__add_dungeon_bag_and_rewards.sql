alter table dungeon_run add column bag_gold integer not null default 0 check (bag_gold >= 0);

create table dungeon_run_loot (
    run_id    uuid        not null references dungeon_run (id),
    position  integer     not null,
    item_code varchar(64) not null references item (code),
    primary key (run_id, position)
);

insert into item (code, name, description, slot, rarity, bonus_max_hp, bonus_attack, bonus_defense, sell_value) values
    ('GOLDEN_PICKAXE', 'Golden Pickaxe', 'Dug out of the deepest hoard. Much shiny, very bonk.', 'WEAPON', 'EPIC', 0, 7, 0, 90);

alter table dungeon add column clear_exp integer not null default 0 check (clear_exp >= 0);

alter table dungeon add column clear_item_code varchar(64) references item (code);

update dungeon set clear_exp = 150, clear_item_code = 'GOLDEN_PICKAXE' where code = 'BONK_MINES';
