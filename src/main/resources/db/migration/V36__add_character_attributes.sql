alter table game_character
    add column alloc_strength       integer not null default 0 check (alloc_strength >= 0),
    add column alloc_agility        integer not null default 0 check (alloc_agility >= 0),
    add column alloc_intelligence   integer not null default 0 check (alloc_intelligence >= 0),
    add column alloc_vitality       integer not null default 0 check (alloc_vitality >= 0),
    add column alloc_luck           integer not null default 0 check (alloc_luck >= 0),
    add column main_attribute_bonus integer not null default 0 check (main_attribute_bonus >= 0);

update game_character
set main_attribute_bonus = greatest(0, (attack - 14 - 2 * (level - 1)) / 10),
    current_hp           = least(current_hp, 60);

alter table game_character
    drop column max_hp,
    drop column attack,
    drop column defense;

update item
set effect_power = 1
where code = 'DOGE_COIN';
