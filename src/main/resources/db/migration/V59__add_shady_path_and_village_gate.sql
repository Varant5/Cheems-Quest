insert into location (code, name, description, encounter_chance) values
    ('SHADY_PATH', 'Very Shady Path',
     'The glade turns into a foggy trail. Fresh paw prints, a cut purse string and a sign pointing west. Much suspicious.',
     0.6),
    ('VILLAGE_GATE', 'Village Gate',
     'Tall walls, a sleepy guard and a crowd of doges nobody looks at twice. Somebody just borrowed your snack. Very village.',
     0.0);

--   VILLAGE_GATE ---- SHADY_PATH
--                         |
--                    MOSSY_GLADE
insert into location_exit (location_code, direction, target_code) values
    ('MOSSY_GLADE',  'NORTH', 'SHADY_PATH'),
    ('SHADY_PATH',   'SOUTH', 'MOSSY_GLADE'),
    ('SHADY_PATH',   'WEST',  'VILLAGE_GATE'),
    ('VILLAGE_GATE', 'EAST',  'SHADY_PATH');

insert into exit_gate (location_code, direction, required_level, required_quest_code, required_item_code) values
    ('SHADY_PATH', 'WEST', 8, null, null);

insert into exit_hotspot (location_code, direction, x, y) values
    ('MOSSY_GLADE',  'NORTH', 50, 12),
    ('SHADY_PATH',   'SOUTH', 50, 92),
    ('SHADY_PATH',   'WEST',  16, 55),
    ('VILLAGE_GATE', 'EAST',  92, 88);

insert into location_spawn (location_code, enemy_code, weight) values
    ('SHADY_PATH', 'MUSHROOM_SHIBE', 2),
    ('SHADY_PATH', 'PIXIE_DOGE',     2);
