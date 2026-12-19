update item
set description = 'Writes spells in burning ink, straight into the air. Such penmanship. Much sizzle.'
where code = 'OWL_FEATHER_QUILL';

update item
set description = 'Frozen stars on a stick. Crackles when it''s cold. Big brain energy.'
where code = 'GALAXY_STAFF';

insert into item (code, name, description, slot, rarity, required_class, bonus_max_hp, bonus_physical_attack,
                  bonus_magic_attack, bonus_physical_defense, bonus_magic_defense, bonus_strength, bonus_agility,
                  bonus_intelligence, bonus_luck, sell_value) values
    ('EMBER_RING',       'Ember Ring',
     'A glowing coal set in a ring. Warm paws all winter. Much fireball.',
     'RING',   'EPIC', 'MAGE', 0, 0, 1, 0, 0, 0, 0, 0, 0, 70),
    ('RAINCLOUD_BOOTS',  'Raincloud Boots',
     'A tiny raincloud follows every step. The puddles are a bonus.',
     'BOOTS',  'EPIC', 'MAGE', 5, 0, 0, 0, 0, 0, 0, 0, 0, 70),
    ('PEBBLE_GAUNTLETS', 'Pebble Gauntlets',
     'Gloves of chipped gargoyle stone. Heavy, cold and very rocky.',
     'GLOVES', 'EPIC', 'MAGE', 5, 0, 0, 1, 0, 0, 0, 0, 0, 70),
    ('STATIC_SCARF',     'Static Scarf',
     'A fuzzy scarf rubbed on a bat. Every hair stands up. Much zap.',
     'NECK',   'EPIC', 'MAGE', 0, 0, 1, 0, 0, 0, 0, 0, 0, 70);

insert into item_passive (item_code, effect, amount) values
    ('APPRENTICE_WAND',   'FIRE_DAMAGE_PERCENT',       5),
    ('BEDTIME_STORYBOOK', 'FIRE_DAMAGE_PERCENT',       5),
    ('STAR_WAND',         'WATER_DAMAGE_PERCENT',     10),
    ('SQUEAKY_ORB',       'EARTH_DAMAGE_PERCENT',     10),
    ('GALAXY_STAFF',      'LIGHTNING_DAMAGE_PERCENT', 10),
    ('OWL_FEATHER_QUILL', 'FIRE_DAMAGE_PERCENT',      10),
    ('MUCH_WOW_GRIMOIRE', 'FIRE_DAMAGE_PERCENT',      10),
    ('MUCH_WOW_GRIMOIRE', 'WATER_DAMAGE_PERCENT',     10),
    ('MUCH_WOW_GRIMOIRE', 'EARTH_DAMAGE_PERCENT',     10),
    ('MUCH_WOW_GRIMOIRE', 'LIGHTNING_DAMAGE_PERCENT', 10),
    ('EMBER_RING',        'FIRE_DAMAGE_PERCENT',      10),
    ('RAINCLOUD_BOOTS',   'WATER_DAMAGE_PERCENT',     10),
    ('RAINCLOUD_BOOTS',   'WATER_RESIST',             10),
    ('PEBBLE_GAUNTLETS',  'EARTH_DAMAGE_PERCENT',     10),
    ('STATIC_SCARF',      'LIGHTNING_DAMAGE_PERCENT', 10);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('APPRENTICE_CORGI_MAGE', 'EMBER_RING',       1),
    ('PIXIE_DOGE',            'RAINCLOUD_BOOTS',  1),
    ('ARCANE_GARGOYLE',       'PEBBLE_GAUNTLETS', 1),
    ('CAVE_BAT_SHIBE',        'STATIC_SCARF',     1);

insert into item (code, name, description, slot, off_hand_kind, rarity, required_class, bonus_max_hp,
                  bonus_physical_attack, bonus_magic_attack, bonus_physical_defense, bonus_magic_defense,
                  bonus_strength, bonus_agility, bonus_intelligence, bonus_luck, sell_value, buy_price) values
    ('MATCHBOX_TOME',     'Matchbox Tome',
     'A little book of very short fire spells. Every page is a match. Do not read in bed.',
     'OFF_HAND', 'TOME', 'COMMON', 'MAGE', 0, 0, 1, 0, 0, 0, 0, 0, 0, 5, 25),
    ('WATER_BALLOON_ORB', 'Water Balloon Orb',
     'Wobbly, squishy and always about to pop. Much splash.',
     'OFF_HAND', 'ORB',  'COMMON', 'MAGE', 0, 0, 1, 0, 0, 0, 0, 0, 0, 5, 25),
    ('PET_ROCK',          'Pet Rock',
     'Very loyal. Very quiet. Very rock. Earth spells listen to it.',
     'OFF_HAND', 'ORB',  'COMMON', 'MAGE', 0, 0, 1, 0, 0, 0, 0, 0, 0, 5, 25),
    ('BATTERY_ORB',       'Battery Orb',
     'A glass ball around a nine-volt battery. Do not lick. Much tingle.',
     'OFF_HAND', 'ORB',  'COMMON', 'MAGE', 0, 0, 1, 0, 0, 0, 0, 0, 0, 5, 25);

insert into item_passive (item_code, effect, amount) values
    ('MATCHBOX_TOME',     'FIRE_DAMAGE_PERCENT',      5),
    ('WATER_BALLOON_ORB', 'WATER_DAMAGE_PERCENT',     5),
    ('PET_ROCK',          'EARTH_DAMAGE_PERCENT',     5),
    ('BATTERY_ORB',       'LIGHTNING_DAMAGE_PERCENT', 5);

insert into shop_item (location_code, item_code) values
    ('CHEEMS_DOGHOUSE', 'MATCHBOX_TOME'),
    ('CHEEMS_DOGHOUSE', 'WATER_BALLOON_ORB'),
    ('CHEEMS_DOGHOUSE', 'PET_ROCK'),
    ('CHEEMS_DOGHOUSE', 'BATTERY_ORB');
