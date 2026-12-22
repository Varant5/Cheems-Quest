update exit_hotspot as h
set x = v.x, y = v.y
from (values
    ('CHEEMS_DOGHOUSE', 'EAST',  93, 47),
    ('WOW_FOREST',      'NORTH', 50, 28),
    ('WOW_FOREST',      'WEST',   5, 51),
    ('WOW_FOREST',      'SOUTH', 51, 92),
    ('BONK_PASS',       'NORTH', 52, 40),
    ('ECHO_CAVE',       'EAST',  86, 50),
    ('MOSSY_GLADE',     'NORTH', 53, 36),
    ('MOSSY_GLADE',     'EAST',  90, 52),
    ('WOWBRARY_HALL',   'WEST',   9, 62),
    ('WOWBRARY_HALL',   'EAST',  90, 62),
    ('THIEVES_DEN',     'UP',    10, 30),
    ('VILLAGE_ALLEY',   'DOWN',  23, 74),
    ('VILLAGE_ALLEY',   'EAST',  74, 90)
) as v (location_code, direction, x, y)
where h.location_code = v.location_code
  and h.direction = v.direction;

update scene_feature as f
set x = v.x, y = v.y
from (values
    ('VILLAGE_SQUARE', 'SHOP',    55, 36),
    ('ECHO_CAVE',      'DUNGEON', 24, 36)
) as v (location_code, feature, x, y)
where f.location_code = v.location_code
  and f.feature = v.feature;

update npc as n
set x = v.x, y = v.y
from (values
    ('NEIGHBOR_DOGE',    67, 49),
    ('TRENCH_COAT_DOGE', 30, 48),
    ('HERMIT_DOGE',      29, 74),
    ('MINER_DOGE',       38, 47),
    ('DOORKEEPER_DOGE',  82, 68),
    ('LIBRARIAN_DOGE',   54, 78),
    ('GUILD_MASTER',     70, 30),
    ('HOODED_DOGE',      47, 55)
) as v (code, x, y)
where n.code = v.code;
