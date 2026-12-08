alter table item add column key_item boolean not null default false;

alter table item add constraint item_key_item_plain check (not key_item or (slot is null and effect is null));

insert into item (code, name, description, slot, rarity, key_item, sell_value) values
    ('LIBRARY_CARD', 'Library Card',
     'Stamped by the pixies. Lets you into the Wowbrary. Much reading. Very quiet.', null, 'RARE', true, 0);

insert into enemy (code, name, max_hp, physical_attack, physical_defense, magic_attack, magic_defense,
                   dodge_percent, crit_percent, exp_reward, loot_chance, gold_min, gold_max, solo) values
    ('HAUNTED_BOOK_DOGE',     'Haunted Book Doge',      70, 12, 10, 24,  4, 10,  5,  60, 0.3, 12, 22, false),
    ('SHUSHING_LIBRARIAN',    'Shushing Librarian',     95, 18,  7, 22,  8,  5,  5,  70, 0.3, 15, 25, false),
    ('APPRENTICE_CORGI_MAGE', 'Apprentice Corgi Mage',  65,  8,  4, 30, 12, 10, 10,  70, 0.3, 15, 28, false),
    ('ARCANE_GARGOYLE',       'Arcane Gargoyle',       140, 24, 16, 14,  3,  0,  5, 110, 0.6, 25, 40, true);

insert into enemy_skill (enemy_code, skill, weight) values
    ('HAUNTED_BOOK_DOGE',     'BORK_BOLT',     2),
    ('HAUNTED_BOOK_DOGE',     'BITE',          1),
    ('SHUSHING_LIBRARIAN',    'BONK',          2),
    ('SHUSHING_LIBRARIAN',    'BRAIN_FREEZE',  1),
    ('APPRENTICE_CORGI_MAGE', 'BORK_BOLT',     2),
    ('APPRENTICE_CORGI_MAGE', 'SUCH_FIREBALL', 2),
    ('ARCANE_GARGOYLE',       'BONK',          2),
    ('ARCANE_GARGOYLE',       'HEADBUTT',      1);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('HAUNTED_BOOK_DOGE',     'BLUE_CRYSTAL',  1),
    ('HAUNTED_BOOK_DOGE',     'DOGE_FUR',      2),
    ('SHUSHING_LIBRARIAN',    'GREEN_CRYSTAL', 1),
    ('SHUSHING_LIBRARIAN',    'DOGE_FUR',      2),
    ('APPRENTICE_CORGI_MAGE', 'RED_CRYSTAL',   2),
    ('APPRENTICE_CORGI_MAGE', 'BLUE_CRYSTAL',  1),
    ('ARCANE_GARGOYLE',       'RED_CRYSTAL',   1),
    ('ARCANE_GARGOYLE',       'BLUE_CRYSTAL',  1),
    ('ARCANE_GARGOYLE',       'GREEN_CRYSTAL', 1);

insert into location (code, name, description, encounter_chance) values
    ('WOWBRARY_HALL', 'Wowbrary Hall',
     'A grand hall of books and stained glass. Some of the books are flying. Some of them bite.', 0.6),
    ('ENDLESS_STACKS', 'Endless Stacks',
     'Shelves taller than Buff Doge. Ladders everywhere. Someone keeps whispering "shhh".', 0.65),
    ('READING_ROOM', 'Much Reading Room',
     'Quiet desks, candles and a purple glow behind a velvet rope. Very forbidden. Much curious.', 0.7);

--   MOSSY_GLADE ---- WOWBRARY_HALL ---- ENDLESS_STACKS ---- READING_ROOM
insert into location_exit (location_code, direction, target_code) values
    ('MOSSY_GLADE',    'EAST', 'WOWBRARY_HALL'),
    ('WOWBRARY_HALL',  'WEST', 'MOSSY_GLADE'),
    ('WOWBRARY_HALL',  'EAST', 'ENDLESS_STACKS'),
    ('ENDLESS_STACKS', 'WEST', 'WOWBRARY_HALL'),
    ('ENDLESS_STACKS', 'EAST', 'READING_ROOM'),
    ('READING_ROOM',   'WEST', 'ENDLESS_STACKS');

insert into location_spawn (location_code, enemy_code, weight) values
    ('WOWBRARY_HALL',  'HAUNTED_BOOK_DOGE',     3),
    ('WOWBRARY_HALL',  'SHUSHING_LIBRARIAN',    1),
    ('ENDLESS_STACKS', 'HAUNTED_BOOK_DOGE',     2),
    ('ENDLESS_STACKS', 'SHUSHING_LIBRARIAN',    2),
    ('ENDLESS_STACKS', 'APPRENTICE_CORGI_MAGE', 1),
    ('READING_ROOM',   'APPRENTICE_CORGI_MAGE', 3),
    ('READING_ROOM',   'SHUSHING_LIBRARIAN',    1),
    ('READING_ROOM',   'ARCANE_GARGOYLE',       1);

insert into exit_gate (location_code, direction, required_level, required_quest_code, required_item_code) values
    ('MOSSY_GLADE',    'EAST', null, null, 'LIBRARY_CARD'),
    ('ENDLESS_STACKS', 'EAST', 7,    null, null);

insert into exit_hotspot (location_code, direction, x, y) values
    ('MOSSY_GLADE',    'EAST', 90, 57),
    ('WOWBRARY_HALL',  'WEST',  5, 53),
    ('WOWBRARY_HALL',  'EAST', 95, 53),
    ('ENDLESS_STACKS', 'WEST',  8, 62),
    ('ENDLESS_STACKS', 'EAST', 92, 62),
    ('READING_ROOM',   'WEST',  6, 56);

insert into quest (code, name, description, objective_type, target_enemy_code, required_amount, reward_exp,
                   reward_item_code, prerequisite_code) values
    ('PIXIE_PAPERWORK', 'Much Paperwork',
     'The library only lets in readers with a card, and the pixies stamp the cards. They will not stamp. Bonk 4 Pixie Doges until one does.',
     'DEFEAT_ENEMY', 'PIXIE_DOGE', 4, 120, 'LIBRARY_CARD', 'LEG_DAY');
