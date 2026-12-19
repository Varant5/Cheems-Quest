insert into item (code, name, description, slot, rarity, required_class, bonus_max_hp, bonus_physical_attack,
                  bonus_magic_attack, bonus_physical_defense, bonus_magic_defense, bonus_strength, bonus_agility,
                  bonus_intelligence, bonus_luck, sell_value) values
    ('HOME_RUN_BALL',          'Home Run Ball',
     'A signed baseball the Head Librarian used as a paperweight. Still hums with one perfect swing. Crafting material.',
     null,   'EPIC',      null,   0, 0, 0, 0, 0, 0, 0, 0, 0, 60),
    ('RING_OF_FOUR_ELEMENTS',  'Ring of Four Elements',
     'Fire, water, earth and lightning, all stuck in one ring and very angry about it. Reactions go boom.',
     'RING', 'LEGENDARY', 'MAGE', 0, 0, 2, 0, 0, 0, 0, 1, 0, 200);

insert into item_passive (item_code, effect, amount) values
    ('LEGENDARY_BONK',        'BONK_STUN_PERCENT',           20),
    ('MUCH_WOW_GRIMOIRE',     'SPELL_COST_DISCOUNT_PERCENT', 20),
    ('MUCH_SNEAK_STILETTO',   'START_HIDDEN_TURNS',           1),
    ('SNOW_CROWN',            'FROST_AURA_PERCENT',          20),
    ('SUCH_WOW_NECKLACE',     'EXPERIENCE_PERCENT',          10),
    ('SUCH_WOW_NECKLACE',     'GOLD_PERCENT',                10),
    ('RING_OF_FOUR_ELEMENTS', 'REACTION_DAMAGE_PERCENT',     30);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('HEAD_LIBRARIAN', 'HOME_RUN_BALL', 3);

insert into recipe (item_code, position) values
    ('LEGENDARY_BONK',        7),
    ('RING_OF_FOUR_ELEMENTS', 8);

insert into recipe_ingredient (recipe_code, item_code, quantity, position) values
    ('LEGENDARY_BONK',        'GOLDEN_PICKAXE',   1, 1),
    ('LEGENDARY_BONK',        'HOME_RUN_BALL',    1, 2),
    ('LEGENDARY_BONK',        'RED_CRYSTAL',      3, 3),
    ('RING_OF_FOUR_ELEMENTS', 'EMBER_RING',       1, 1),
    ('RING_OF_FOUR_ELEMENTS', 'RAINCLOUD_BOOTS',  1, 2),
    ('RING_OF_FOUR_ELEMENTS', 'PEBBLE_GAUNTLETS', 1, 3),
    ('RING_OF_FOUR_ELEMENTS', 'STATIC_SCARF',     1, 4);
