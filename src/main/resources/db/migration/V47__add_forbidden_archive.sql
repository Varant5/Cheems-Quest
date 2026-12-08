update item set bonus_magic_defense = 3 where code = 'ENCYCLOPEDIA_BONK';

insert into enemy (code, name, max_hp, physical_attack, physical_defense, magic_attack, magic_defense,
                   dodge_percent, crit_percent, exp_reward, loot_chance, gold_min, gold_max, solo) values
    ('LICH_DOGE', 'Lich Doge', 300, 26, 6, 22, 14, 5, 10, 350, 0.0, 120, 180, true);

insert into enemy_skill (enemy_code, phase, skill, weight) values
    ('LICH_DOGE', 1, 'BONK',          3),
    ('LICH_DOGE', 1, 'BORK_BOLT',     1),
    ('LICH_DOGE', 1, 'TOXIC_DROOL',   1),
    ('LICH_DOGE', 2, 'BITE',          2),
    ('LICH_DOGE', 2, 'SUCH_FIREBALL', 2),
    ('LICH_DOGE', 2, 'HEADBUTT',      1);

insert into enemy_phase (enemy_code, phase, hp_threshold, announcement) values
    ('LICH_DOGE', 2, 0.4, 'Lich Doge cracks its jar of souls. Much undead. Very angry. It fights twice as dirty now.');

insert into location (code, name, description, encounter_chance) values
    ('FORBIDDEN_SECTION', 'Forbidden Section',
     'Chained books, purple lanterns and a tunnel into the deep archive. A sign says: NO DOGES. Very ignored.', 0.6);

--   FORBIDDEN_SECTION
--          |
--     READING_ROOM
insert into location_exit (location_code, direction, target_code) values
    ('READING_ROOM',      'NORTH', 'FORBIDDEN_SECTION'),
    ('FORBIDDEN_SECTION', 'SOUTH', 'READING_ROOM');

insert into location_spawn (location_code, enemy_code, weight) values
    ('FORBIDDEN_SECTION', 'SHUSHING_LIBRARIAN',    2),
    ('FORBIDDEN_SECTION', 'APPRENTICE_CORGI_MAGE', 2),
    ('FORBIDDEN_SECTION', 'ARCANE_GARGOYLE',       1);

insert into exit_gate (location_code, direction, required_level, required_quest_code, required_item_code) values
    ('READING_ROOM', 'NORTH', null, 'OVERDUE', null);

insert into exit_hotspot (location_code, direction, x, y) values
    ('READING_ROOM',      'NORTH', 50, 37),
    ('FORBIDDEN_SECTION', 'SOUTH', 37, 86);

insert into dungeon (code, name, description, entrance_code, required_level, layers, min_width, max_width, boss_code,
                     treasure_gold_min, treasure_gold_max, clear_exp, clear_item_code, material_chance) values
    ('FORBIDDEN_ARCHIVE', 'Forbidden Archive',
     'Stacks below the stacks. The shelves move every time you blink. A Lich Doge guards the oldest book of all.',
     'FORBIDDEN_SECTION', 8, 7, 2, 3, 'LICH_DOGE', 25, 55, 300, 'MANA_CRYSTAL_AMULET', 0.25);

insert into dungeon_room_type (dungeon_code, room_type, weight) values
    ('FORBIDDEN_ARCHIVE', 'FIGHT',    5),
    ('FORBIDDEN_ARCHIVE', 'ELITE',    2),
    ('FORBIDDEN_ARCHIVE', 'TREASURE', 2),
    ('FORBIDDEN_ARCHIVE', 'REST',     1);

insert into dungeon_enemy (dungeon_code, enemy_code, weight) values
    ('FORBIDDEN_ARCHIVE', 'HAUNTED_BOOK_DOGE',     3),
    ('FORBIDDEN_ARCHIVE', 'APPRENTICE_CORGI_MAGE', 2),
    ('FORBIDDEN_ARCHIVE', 'SHUSHING_LIBRARIAN',    2);

insert into dungeon_treasure (dungeon_code, item_code, weight) values
    ('FORBIDDEN_ARCHIVE', 'CHEEMSBURGER',    4),
    ('FORBIDDEN_ARCHIVE', 'ANCIENT_PAGE',    3),
    ('FORBIDDEN_ARCHIVE', 'LUCKY_DICE',      2),
    ('FORBIDDEN_ARCHIVE', 'READING_GLASSES', 2),
    ('FORBIDDEN_ARCHIVE', 'WIZARD_HAT',      1);

insert into dungeon_material (dungeon_code, item_code, weight) values
    ('FORBIDDEN_ARCHIVE', 'ANCIENT_PAGE', 2),
    ('FORBIDDEN_ARCHIVE', 'BLUE_CRYSTAL', 1),
    ('FORBIDDEN_ARCHIVE', 'RED_CRYSTAL',  1);

insert into scene_feature (location_code, feature, x, y) values
    ('FORBIDDEN_SECTION', 'DUNGEON', 64, 56);

insert into quest (code, name, description, objective_type, target_dungeon_code, required_amount, reward_exp,
                   reward_item_code, prerequisite_code) values
    ('FORBIDDEN_KNOWLEDGE', 'Much Forbidden, Very Knowledge',
     'Below the Forbidden Section the archive rearranges itself on every visit. A Lich Doge reads the oldest book down there. Clear the Forbidden Archive once.',
     'CLEAR_DUNGEON', 'FORBIDDEN_ARCHIVE', 1, 400, 'DOGE_COIN', 'OVERDUE');
