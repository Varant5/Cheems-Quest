update item set bonus_magic_attack = 7, bonus_intelligence = 1 where code = 'OWL_FEATHER_QUILL';
update item set bonus_intelligence = 1 where code in ('WIZARD_HAT', 'STARRY_ROBE');
update item set bonus_magic_attack = 2 where code = 'MANA_CRYSTAL_AMULET';
update item set bonus_physical_attack = 6, bonus_agility = 1 where code = 'BOOKMARK_SHIV';

insert into enemy (code, name, max_hp, physical_attack, physical_defense, magic_attack, magic_defense,
                   dodge_percent, crit_percent, exp_reward, loot_chance, gold_min, gold_max, solo) values
    ('HEAD_LIBRARIAN', 'Head Librarian', 285, 25, 6, 22, 16, 5, 10, 300, 1.0, 90, 130, true);

insert into enemy_skill (enemy_code, phase, skill, weight) values
    ('HEAD_LIBRARIAN', 1, 'BONK',           3),
    ('HEAD_LIBRARIAN', 1, 'BORK_BOLT',      1),
    ('HEAD_LIBRARIAN', 1, 'BRAIN_FREEZE',   1),
    ('HEAD_LIBRARIAN', 2, 'BITE',           2),
    ('HEAD_LIBRARIAN', 2, 'HEADBUTT',       1),
    ('HEAD_LIBRARIAN', 2, 'SUCH_FIREBALL',  1),
    ('HEAD_LIBRARIAN', 2, 'MUCH_ZAP_STORM', 1);

insert into enemy_phase (enemy_code, phase, hp_threshold, announcement) values
    ('HEAD_LIBRARIAN', 2, 0.5, 'Head Librarian slams the big book shut. LIBRARY IS CLOSED! Books start flying.');

insert into enemy_loot (enemy_code, item_code, weight) values
    ('HEAD_LIBRARIAN', 'OWL_FEATHER_QUILL', 2),
    ('HEAD_LIBRARIAN', 'STARRY_ROBE',       2),
    ('HEAD_LIBRARIAN', 'BOOKMARK_SHIV',     2),
    ('HEAD_LIBRARIAN', 'ENCYCLOPEDIA_BONK', 2),
    ('HEAD_LIBRARIAN', 'ANCIENT_PAGE',      1);

insert into location_spawn (location_code, enemy_code, weight) values
    ('READING_ROOM', 'HEAD_LIBRARIAN', 2);

insert into quest (code, name, description, objective_type, target_item_code, required_amount, reward_exp,
                   reward_item_code, prerequisite_code) values
    ('LOST_PAGES', 'Much Lost Pages',
     'The Wowbrary is missing pages from every book. The monk thinks the flying books ate them. Find 5 Ancient Pages.',
     'COLLECT_ITEM', 'ANCIENT_PAGE', 5, 200, 'READING_GLASSES', 'PIXIE_PAPERWORK');

insert into quest (code, name, description, objective_type, target_enemy_code, required_amount, reward_exp,
                   reward_item_code, prerequisite_code) values
    ('OVERDUE', 'Very Overdue',
     'The Head Librarian guards the Reading Room and the purple door behind it. She says your books are 300 years overdue. Bonk her.',
     'DEFEAT_ENEMY', 'HEAD_LIBRARIAN', 1, 400, 'MANA_CRYSTAL_AMULET', 'LOST_PAGES');
