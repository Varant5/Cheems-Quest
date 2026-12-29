insert into enemy (code, name, max_hp, physical_attack, physical_defense, magic_attack, magic_defense,
                   dodge_percent, crit_percent, exp_reward, loot_chance, gold_min, gold_max, solo,
                   fire_resist, water_resist, earth_resist, lightning_resist) values
    ('SKELETON_DOGE', 'Skeleton Doge', 75, 20, 6, 0, 4, 5, 5, 45, 0.30, 8, 15, false, -25, 0, 25, 0);

insert into enemy_skill (enemy_code, phase, skill, weight) values
    ('SKELETON_DOGE', 1, 'BONE_BONK',  3),
    ('SKELETON_DOGE', 1, 'WRIST_TOSS', 2),
    ('LICH_DOGE',     2, 'RAISE_DEAD', 2);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('SKELETON_DOGE', 'ANCIENT_PAGE', 2),
    ('SKELETON_DOGE', 'BLUE_CRYSTAL', 1);

insert into dungeon_enemy (dungeon_code, enemy_code, weight) values
    ('FORBIDDEN_ARCHIVE', 'SKELETON_DOGE', 1);
