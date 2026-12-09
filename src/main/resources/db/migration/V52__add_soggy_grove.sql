insert into location (code, name, description, encounter_chance) values
    ('SOGGY_GROVE', 'Soggy Grove',
     'Where the forest gives up and the swamp takes over. Lanterns flicker over the puddles. Very damp. Such mushrooms.',
     0.55);

--   MUCH_SWAMP ---- SOGGY_GROVE ---- WOW_FOREST
update location_exit set target_code = 'SOGGY_GROVE' where location_code = 'WOW_FOREST' and direction = 'WEST';
update location_exit set target_code = 'SOGGY_GROVE' where location_code = 'MUCH_SWAMP' and direction = 'EAST';

insert into location_exit (location_code, direction, target_code) values
    ('SOGGY_GROVE', 'EAST', 'WOW_FOREST'),
    ('SOGGY_GROVE', 'WEST', 'MUCH_SWAMP');

insert into exit_hotspot (location_code, direction, x, y) values
    ('SOGGY_GROVE', 'EAST', 90, 77),
    ('SOGGY_GROVE', 'WEST', 8,  79);

insert into location_spawn (location_code, enemy_code, weight) values
    ('SOGGY_GROVE', 'LIL_DOGE',    2),
    ('SOGGY_GROVE', 'SOGGY_SHIBE', 2);
