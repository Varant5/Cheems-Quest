insert into enemy (code, name, max_hp, physical_attack, physical_defense, magic_attack, magic_defense,
                   dodge_percent, crit_percent, exp_reward, loot_chance, gold_min, gold_max) values
    ('MUSHROOM_SHIBE', 'Mushroom Shibe', 80, 15, 6, 21, 5,  0,  5, 50, 0.35, 10, 18),
    ('PIXIE_DOGE',     'Pixie Doge',     55,  8, 3, 24, 10, 20, 10, 55, 0.35, 12, 20);

insert into enemy_skill (enemy_code, skill, weight) values
    ('MUSHROOM_SHIBE', 'TOXIC_DROOL',  2),
    ('MUSHROOM_SHIBE', 'BONK',         2),
    ('PIXIE_DOGE',     'BORK_BOLT',    3),
    ('PIXIE_DOGE',     'BRAIN_FREEZE', 1);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('MUSHROOM_SHIBE', 'GREEN_CRYSTAL', 2),
    ('MUSHROOM_SHIBE', 'DOGE_FUR',      3),
    ('PIXIE_DOGE',     'BLUE_CRYSTAL',  2),
    ('PIXIE_DOGE',     'DOGE_FUR',      2);

insert into location (code, name, description, encounter_chance) values
    ('MOSSY_GLADE', 'Much Mossy Glade',
     'A quiet glade behind the magic mirror. Fireflies, giant mushrooms and an old library covered in ivy. Very whisper.',
     0.6);

--   MOSSY_GLADE
--        |
--   BUFF_DOGE_TOWER
insert into location_exit (location_code, direction, target_code) values
    ('BUFF_DOGE_TOWER', 'NORTH', 'MOSSY_GLADE'),
    ('MOSSY_GLADE',     'SOUTH', 'BUFF_DOGE_TOWER');

insert into location_spawn (location_code, enemy_code, weight) values
    ('MOSSY_GLADE', 'MUSHROOM_SHIBE', 3),
    ('MOSSY_GLADE', 'PIXIE_DOGE',     2);

insert into exit_gate (location_code, direction, required_level, required_quest_code, required_item_code) values
    ('BUFF_DOGE_TOWER', 'NORTH', 6, 'LEG_DAY', null);

insert into exit_hotspot (location_code, direction, x, y) values
    ('BUFF_DOGE_TOWER', 'NORTH', 50, 31),
    ('MOSSY_GLADE',     'SOUTH', 52, 92);
