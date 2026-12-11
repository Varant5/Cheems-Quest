insert into location (code, name, description, encounter_chance) values
    ('BUFF_DOGE_RECEPTION', 'Buff Doge Tower',
     'The lobby of Buff Doge Tower. Trophies everywhere, receptionist nowhere. Such marble. Very gains.', 0.0),
    ('BUFF_DOGE_OFFICE', 'Tower Office',
     'A quiet office that smells of coffee and protein shakes. Somebody important works here. Much paperwork.', 0.0),
    ('BUFF_DOGE_FITNESS', 'Fitness Floor',
     'Treadmills, bikes and a view over the whole forest. Nobody is running. Very cardio.', 0.0),
    ('BUFF_DOGE_WEIGHT_ROOM', 'Weight Room',
     'The top floor. Huge windows, even huger barbells. The air is forty percent chalk. Much lift.', 0.0),
    ('BUFF_DOGE_BASEMENT', 'Tower Basement',
     'Behind a vault door, under a single lamp, the real training happens. Buff Doge flexes menacingly.', 1.0);

--   +2  BUFF_DOGE_WEIGHT_ROOM
--   +1  BUFF_DOGE_FITNESS
--    0       MOSSY_GLADE
--                 |
--        BUFF_DOGE_RECEPTION ---- BUFF_DOGE_OFFICE
--                 |
--             WOW_FOREST
--   -1  BUFF_DOGE_BASEMENT
delete from exit_hotspot where location_code = 'BUFF_DOGE_TOWER';
delete from exit_gate where location_code = 'BUFF_DOGE_TOWER';
delete from location_exit where location_code = 'BUFF_DOGE_TOWER';
delete from location_spawn where location_code = 'BUFF_DOGE_TOWER';

update location_exit set target_code = 'BUFF_DOGE_RECEPTION' where target_code = 'BUFF_DOGE_TOWER';

insert into location_exit (location_code, direction, target_code) values
    ('BUFF_DOGE_RECEPTION',   'NORTH', 'MOSSY_GLADE'),
    ('BUFF_DOGE_RECEPTION',   'SOUTH', 'WOW_FOREST'),
    ('BUFF_DOGE_RECEPTION',   'EAST',  'BUFF_DOGE_OFFICE'),
    ('BUFF_DOGE_RECEPTION',   'UP',    'BUFF_DOGE_FITNESS'),
    ('BUFF_DOGE_RECEPTION',   'DOWN',  'BUFF_DOGE_BASEMENT'),
    ('BUFF_DOGE_OFFICE',      'WEST',  'BUFF_DOGE_RECEPTION'),
    ('BUFF_DOGE_FITNESS',     'DOWN',  'BUFF_DOGE_RECEPTION'),
    ('BUFF_DOGE_FITNESS',     'UP',    'BUFF_DOGE_WEIGHT_ROOM'),
    ('BUFF_DOGE_WEIGHT_ROOM', 'DOWN',  'BUFF_DOGE_FITNESS'),
    ('BUFF_DOGE_BASEMENT',    'UP',    'BUFF_DOGE_RECEPTION');

insert into exit_gate (location_code, direction, required_level, required_quest_code, required_item_code) values
    ('BUFF_DOGE_RECEPTION', 'NORTH', 6, 'LEG_DAY', null);

insert into exit_hotspot (location_code, direction, x, y) values
    ('BUFF_DOGE_RECEPTION',   'NORTH', 51, 58),
    ('BUFF_DOGE_RECEPTION',   'SOUTH', 50, 92),
    ('BUFF_DOGE_RECEPTION',   'EAST',  92, 66),
    ('BUFF_DOGE_RECEPTION',   'UP',    21, 45),
    ('BUFF_DOGE_RECEPTION',   'DOWN',  35, 74),
    ('BUFF_DOGE_OFFICE',      'WEST',  10, 85),
    ('BUFF_DOGE_FITNESS',     'UP',    89, 35),
    ('BUFF_DOGE_FITNESS',     'DOWN',  14, 88),
    ('BUFF_DOGE_WEIGHT_ROOM', 'DOWN',  33, 58),
    ('BUFF_DOGE_BASEMENT',    'UP',    50, 42);

insert into location_spawn (location_code, enemy_code, weight) values
    ('BUFF_DOGE_BASEMENT', 'BUFF_DOGE', 1);

insert into visited_location (character_id, location_code)
select character_id, 'BUFF_DOGE_RECEPTION' from visited_location where location_code = 'BUFF_DOGE_TOWER'
on conflict do nothing;
delete from visited_location where location_code = 'BUFF_DOGE_TOWER';

update game_character set location_code = 'BUFF_DOGE_RECEPTION' where location_code = 'BUFF_DOGE_TOWER';

delete from location where code = 'BUFF_DOGE_TOWER';
