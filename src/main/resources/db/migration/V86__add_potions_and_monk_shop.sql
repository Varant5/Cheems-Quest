insert into item (code, name, description, slot, rarity, effect, effect_power, sell_value, buy_price) values
    ('DOUBLE_CHEEMSBURGER', 'Double Cheemsburger',
     'Two patties, two cheeses, zero regrets. Heals 80 HP.',
     null, 'COMMON', 'HEAL', 80, 12, 40),
    ('FEAST_PLATTER', 'Much Feast Platter',
     'A whole family dinner, eaten alone in one bite. Heals 160 HP. Very chonk.',
     null, 'RARE', 'HEAL', 160, 25, 90),
    ('BORK_SODA', 'Blue Bork Soda',
     'Fizzy, blue and full of arcane sugar. Restores 40 mana in a fight. Wizards only, much tingle.',
     null, 'COMMON', 'RESTORE_MANA', 40, 6, 25),
    ('GALAXY_BRAIN_JUICE', 'Galaxy Brain Juice',
     'Tastes like stars and homework. Fills the mana pool to the brim in a fight.',
     null, 'RARE', 'RESTORE_MANA', 100, 15, 60),
    ('ENERGY_BONE', 'Energy Bone',
     'Chewy, crunchy, caffeinated. Restores 40 stamina in a fight. Much zoom.',
     null, 'COMMON', 'RESTORE_STAMINA', 40, 6, 25),
    ('ZOOMIES_DRINK', 'Zoomies Drink',
     'One sip and the tail spins on its own. Fills stamina to the top in a fight.',
     null, 'RARE', 'RESTORE_STAMINA', 100, 15, 60);

update location
set shopkeeper_code     = 'monk',
    shopkeeper_name     = 'Monk Doge',
    shopkeeper_greeting = 'Tea heals the body, but a long fight needs more. Take what you need, pay what is fair. Much balance.'
where code = 'MONKS_NOOK';

insert into scene_feature (location_code, feature, x, y) values
    ('MONKS_NOOK', 'SHOP', 17, 56);

insert into shop_item (location_code, item_code) values
    ('CHEEMS_DOGHOUSE', 'BORK_SODA'),
    ('CHEEMS_DOGHOUSE', 'ENERGY_BONE'),
    ('VILLAGE_SQUARE',  'DOUBLE_CHEEMSBURGER'),
    ('VILLAGE_SQUARE',  'FEAST_PLATTER'),
    ('VILLAGE_SQUARE',  'ENERGY_BONE'),
    ('VILLAGE_SQUARE',  'ZOOMIES_DRINK'),
    ('MONKS_NOOK',      'DOUBLE_CHEEMSBURGER'),
    ('MONKS_NOOK',      'BORK_SODA'),
    ('MONKS_NOOK',      'GALAXY_BRAIN_JUICE');
