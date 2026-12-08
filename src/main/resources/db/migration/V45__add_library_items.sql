insert into item (code, name, description, slot, rarity, required_class, bonus_max_hp, bonus_physical_attack,
                  bonus_magic_attack, bonus_physical_defense, bonus_magic_defense, bonus_strength, bonus_agility,
                  bonus_intelligence, bonus_luck, sell_value) values
    ('ANCIENT_PAGE',        'Ancient Page',
     'A loose page full of glowing runes. Much old. Very smart. Crafting material.',
     null,     'RARE', null,     0, 0, 0, 0, 0, 0, 0, 0, 0, 12),
    ('OWL_FEATHER_QUILL',   'Owl Feather Quill',
     'Writes spells straight into the air. Such penmanship. Much zap.',
     'WEAPON', 'EPIC', 'MAGE',   0, 0, 8, 0, 1, 0, 0, 2, 0, 90),
    ('WIZARD_HAT',          'Wizard Hat',
     'Pointy, purple and full of ideas. Ears stick out of two little holes.',
     'HEAD',   'RARE', 'MAGE',   5, 0, 0, 0, 2, 0, 0, 2, 0, 35),
    ('STARRY_ROBE',         'Starry Robe',
     'A robe stitched from the night sky. Very comfy. Much galaxy.',
     'BODY',   'EPIC', 'MAGE',  15, 0, 0, 1, 4, 0, 0, 2, 0, 60),
    ('MANA_CRYSTAL_AMULET', 'Mana Crystal Amulet',
     'A purple crystal that hums with stolen library magic. Very sparkle.',
     'NECK',   'EPIC', null,     5, 0, 3, 0, 3, 0, 0, 0, 0, 60),
    ('BOOKMARK_SHIV',       'Bookmark Shiv',
     'A sharpened bookmark. Never lose your page, or your enemy.',
     'WEAPON', 'EPIC', 'ROGUE',  0, 7, 0, 0, 0, 0, 2, 0, 1, 85),
    ('ENCYCLOPEDIA_BONK',   'Encyclopedia Bonk',
     'Volume A to Z, bound in leather and violence. Much knowledge per bonk.',
     'WEAPON', 'EPIC', 'WARRIOR', 15, 7, 0, 1, 0, 0, 0, 0, 0, 85),
    ('READING_GLASSES',     'Reading Glasses',
     'Tiny round glasses. Spot every typo and every weak spot.',
     'HEAD',   'RARE', null,     0, 0, 0, 0, 1, 0, 0, 1, 2, 30);

delete from enemy_loot where enemy_code = 'HAUNTED_BOOK_DOGE' and item_code = 'DOGE_FUR';

insert into enemy_loot (enemy_code, item_code, weight) values
    ('HAUNTED_BOOK_DOGE',     'ANCIENT_PAGE',        4),
    ('HAUNTED_BOOK_DOGE',     'BOOKMARK_SHIV',       1),
    ('HAUNTED_BOOK_DOGE',     'READING_GLASSES',     1),
    ('SHUSHING_LIBRARIAN',    'ANCIENT_PAGE',        2),
    ('SHUSHING_LIBRARIAN',    'READING_GLASSES',     1),
    ('SHUSHING_LIBRARIAN',    'STARRY_ROBE',         1),
    ('APPRENTICE_CORGI_MAGE', 'ANCIENT_PAGE',        2),
    ('APPRENTICE_CORGI_MAGE', 'WIZARD_HAT',          2),
    ('APPRENTICE_CORGI_MAGE', 'OWL_FEATHER_QUILL',   1),
    ('ARCANE_GARGOYLE',       'ANCIENT_PAGE',        2),
    ('ARCANE_GARGOYLE',       'ENCYCLOPEDIA_BONK',   2),
    ('ARCANE_GARGOYLE',       'MANA_CRYSTAL_AMULET', 1);

insert into recipe (item_code, position) values
    ('MANA_CRYSTAL_AMULET', 4);

insert into recipe_ingredient (recipe_code, item_code, quantity, position) values
    ('MANA_CRYSTAL_AMULET', 'ANCIENT_PAGE', 3, 1),
    ('MANA_CRYSTAL_AMULET', 'BLUE_CRYSTAL', 1, 2),
    ('MANA_CRYSTAL_AMULET', 'RED_CRYSTAL',  1, 3);
