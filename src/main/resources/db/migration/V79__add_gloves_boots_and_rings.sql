insert into item (code, name, description, slot, rarity, required_class, bonus_max_hp, bonus_physical_attack,
                  bonus_magic_attack, bonus_physical_defense, bonus_magic_defense, bonus_strength, bonus_agility,
                  bonus_intelligence, bonus_luck, sell_value) values
    ('GARDENING_GLOVES',     'Gardening Gloves',
     'A little muddy, a little holey. Keeps the paws clean during bonks.',
     'GLOVES', 'COMMON', null,      0, 0, 0, 1, 0, 0, 0, 0, 0, 5),
    ('PLASTIC_RING',         'Plastic Ring',
     'Came out of a cereal box. Feels lucky anyway. Such jewel.',
     'RING',   'COMMON', null,      0, 0, 0, 0, 0, 0, 0, 0, 1, 5),
    ('FLUFFY_SLIPPERS',      'Fluffy Slippers',
     'Karen wears them to yell at the mailman. Very comfy, much stomp.',
     'BOOTS',  'COMMON', null,      5, 0, 0, 0, 0, 0, 0, 0, 0, 5),
    ('RUBBER_BOOTS',         'Rubber Boots',
     'Bright yellow, slightly too big. The swamp stays outside. Mostly.',
     'BOOTS',  'COMMON', null,      5, 0, 0, 0, 0, 0, 0, 0, 0, 6),
    ('BOXING_GLOVES',        'Boxing Gloves',
     'Left behind after a very intense cardio session. Much punch.',
     'GLOVES', 'RARE',   'WARRIOR', 0, 1, 0, 0, 0, 0, 0, 0, 0, 25),
    ('RUNNING_SHOES',        'Running Shoes',
     'Light, bouncy and still warm. Gotta go fast.',
     'BOOTS',  'RARE',   'ROGUE',   0, 0, 0, 0, 0, 0, 1, 0, 0, 25),
    ('RING_LIGHT',           'Ring Light',
     'A tiny ring with a tiny lamp. Every spell looks great on camera.',
     'RING',   'RARE',   'MAGE',    0, 0, 1, 0, 0, 0, 0, 0, 0, 25),
    ('GYM_MEMBERSHIP_RING',  'Gym Membership Ring',
     'Lifetime membership. Never used once. Still feels healthier.',
     'RING',   'RARE',   null,      6, 0, 0, 0, 0, 0, 0, 0, 0, 25),
    ('CLIMBING_BOOTS',       'Climbing Boots',
     'Goat-approved grip for very steep rocks. Much hike.',
     'BOOTS',  'RARE',   null,      0, 0, 0, 1, 0, 0, 0, 0, 0, 25),
    ('BAT_WING_GLOVES',      'Bat Wing Gloves',
     'Thin, dark and silent. Paws find the soft spots in the dark.',
     'GLOVES', 'RARE',   'ROGUE',   0, 0, 0, 0, 0, 0, 0, 0, 0, 25),
    ('SNOW_STALKER_BOOTS',   'Snow Stalker Boots',
     'Made from the Snow Doge''s spare fur. Leaves no tracks. Very sneak.',
     'BOOTS',  'EPIC',   'ROGUE',   0, 0, 0, 1, 0, 0, 2, 0, 0, 70),
    ('PROSPECTOR_GAUNTLETS', 'Prospector Gauntlets',
     'Heavy iron gloves that dug through a mountain. Much gold, very bonk.',
     'GLOVES', 'EPIC',   'WARRIOR', 5, 2, 0, 1, 0, 0, 0, 0, 0, 70),
    ('GOLD_NUGGET_RING',     'Gold Nugget Ring',
     'A raw nugget on a wire. Gold Digger''s favourite. Hums with greed.',
     'RING',   'EPIC',   'MAGE',    0, 0, 2, 0, 0, 0, 0, 0, 0, 70),
    ('GOAT_HORN_AMULET',     'Goat Horn Amulet',
     'A curled horn on a leather cord. Smells like mountain. Much sturdy.',
     'NECK',   'EPIC',   null,     10, 0, 0, 2, 2, 0, 0, 0, 0, 70),
    ('PICKPOCKET_GLOVES',    'Pickpocket Gloves',
     'Fingerless, of course. Pockets open by themselves. Such skill.',
     'GLOVES', 'RARE',   'ROGUE',   0, 0, 0, 0, 0, 0, 1, 0, 0, 30),
    ('SLIPPERS_OF_SILENCE',  'Slippers of Silence',
     'The librarian''s secret. Not a single squeak. Shhh.',
     'BOOTS',  'RARE',   'MAGE',    0, 0, 0, 0, 0, 0, 0, 1, 0, 30),
    ('GUARD_BOOTS',          'Guard Boots',
     'Standard issue of the town watch. Heavy, polished, very stompy.',
     'BOOTS',  'RARE',   'WARRIOR', 5, 0, 0, 1, 0, 0, 0, 0, 0, 30);

insert into item_passive (item_code, effect, amount) values
    ('RUBBER_BOOTS',      'WATER_RESIST',            10),
    ('BOXING_GLOVES',     'PHYSICAL_DAMAGE_PERCENT',  5),
    ('BAT_WING_GLOVES',   'CRIT_PERCENT',             3),
    ('GOLD_NUGGET_RING',  'GOLD_PERCENT',             5),
    ('PICKPOCKET_GLOVES', 'CRIT_PERCENT',             3);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('LIL_DOGE',           'GARDENING_GLOVES',     1),
    ('LIL_DOGE',           'PLASTIC_RING',         1),
    ('KAREN_DOGE',         'FLUFFY_SLIPPERS',      1),
    ('SOGGY_SHIBE',        'RUBBER_BOOTS',         1),
    ('FITNESS_DOGE',       'BOXING_GLOVES',        1),
    ('FITNESS_DOGE',       'RUNNING_SHOES',        1),
    ('INFLUENCER_DOGE',    'RING_LIGHT',           1),
    ('UPPERPART_DOGE',     'GYM_MEMBERSHIP_RING',  1),
    ('MOUNTAIN_GOAT_DOGE', 'CLIMBING_BOOTS',       1),
    ('CAVE_BAT_SHIBE',     'BAT_WING_GLOVES',      1),
    ('SNOW_DOGE',          'SNOW_STALKER_BOOTS',   2),
    ('GOLD_DIGGER_DOGE',   'PROSPECTOR_GAUNTLETS', 1),
    ('GOLD_DIGGER_DOGE',   'GOLD_NUGGET_RING',     1),
    ('PICKPOCKET_SHIBE',   'PICKPOCKET_GLOVES',    1),
    ('SHUSHING_LIBRARIAN', 'SLIPPERS_OF_SILENCE',  1),
    ('TOWN_WATCH_DOGE',    'GUARD_BOOTS',          1);

insert into dungeon_treasure (dungeon_code, item_code, weight) values
    ('BONK_MINES', 'GOAT_HORN_AMULET', 1);

update enemy set max_hp = 155 where code = 'BUFF_DOGE';
update enemy set max_hp = 195, physical_defense = physical_defense + 2 where code = 'GOLD_DIGGER_DOGE';
update enemy set max_hp = 180 where code = 'SNOW_DOGE';
update enemy set max_hp = 355 where code = 'HEAD_LIBRARIAN';
update enemy set max_hp = 350, physical_defense = physical_defense + 1 where code = 'LICH_DOGE';
update enemy set max_hp = 335 where code = 'BANKER_DOGE';
