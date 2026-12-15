alter table dungeon_room_type drop constraint dungeon_room_type_room_type_check;
alter table dungeon_room_type add constraint dungeon_room_type_room_type_check
    check (room_type in ('FIGHT', 'ELITE', 'TREASURE', 'REST', 'LOCKED_CHEST', 'TRAP', 'GUARD_POST'));

insert into enemy (code, name, max_hp, physical_attack, physical_defense, magic_attack, magic_defense,
                   dodge_percent, crit_percent, exp_reward, loot_chance, gold_min, gold_max, solo) values
    ('BANKER_DOGE', 'Much Rich Banker Doge', 280, 24, 12, 6, 10, 5, 10, 380, 0.0, 150, 230, true);

insert into enemy_skill (enemy_code, phase, skill, weight) values
    ('BANKER_DOGE', 1, 'BONK',             3),
    ('BANKER_DOGE', 1, 'CARNET_TOSS',      1),
    ('BANKER_DOGE', 2, 'BITE',             2),
    ('BANKER_DOGE', 2, 'STUNNING_RESPECT', 1),
    ('BANKER_DOGE', 2, 'CARNET_TOSS',      1);

insert into enemy_phase (enemy_code, phase, hp_threshold, announcement) values
    ('BANKER_DOGE', 2, 0.5,
     'Much Rich Banker Doge slams the vault alarm. "Interest rates just went UP!" He fights like his bonus depends on it.');

insert into dungeon (code, name, description, entrance_code, required_level, layers, min_width, max_width, boss_code,
                     treasure_gold_min, treasure_gold_max, clear_exp, clear_item_code, material_chance) values
    ('BORK_BANK_VAULT', 'Bork Bank Vault',
     'The guild tunnel ends under the village bank. Locked chests, tripwires and sleepy guards between you and the biggest vault in Doge land.',
     'THIEVES_DEN', 9, 6, 2, 3, 'BANKER_DOGE', 40, 80, 350, 'LUCKY_DICE', 0.2);

insert into dungeon_room_type (dungeon_code, room_type, weight) values
    ('BORK_BANK_VAULT', 'FIGHT',        3),
    ('BORK_BANK_VAULT', 'ELITE',        1),
    ('BORK_BANK_VAULT', 'TREASURE',     1),
    ('BORK_BANK_VAULT', 'REST',         1),
    ('BORK_BANK_VAULT', 'LOCKED_CHEST', 2),
    ('BORK_BANK_VAULT', 'TRAP',         2),
    ('BORK_BANK_VAULT', 'GUARD_POST',   3);

insert into dungeon_enemy (dungeon_code, enemy_code, weight) values
    ('BORK_BANK_VAULT', 'TOWN_WATCH_DOGE',  3),
    ('BORK_BANK_VAULT', 'PICKPOCKET_SHIBE', 2);

insert into dungeon_treasure (dungeon_code, item_code, weight) values
    ('BORK_BANK_VAULT', 'CHEEMSBURGER', 3),
    ('BORK_BANK_VAULT', 'LUCKY_DICE',   3),
    ('BORK_BANK_VAULT', 'STOLEN_PURSE', 2),
    ('BORK_BANK_VAULT', 'BANDIT_MASK',  1);

insert into dungeon_material (dungeon_code, item_code, weight) values
    ('BORK_BANK_VAULT', 'RED_CRYSTAL', 2),
    ('BORK_BANK_VAULT', 'DOGE_FUR',    1);

insert into scene_feature (location_code, feature, x, y) values
    ('THIEVES_DEN', 'DUNGEON', 90, 28);

insert into quest (code, name, description, objective_type, target_dungeon_code, required_amount, reward_exp,
                   reward_gold, reward_item_code, prerequisite_code, required_level, giver_npc_code) values
    ('BIG_HEIST', 'Such Heist, Very Vault',
     'The Guild Master''s tunnel leads straight under the Bork Bank. Sneak, pick and bonk your way down to the vault and clear it once.',
     'CLEAR_DUNGEON', 'BORK_BANK_VAULT', 1, 450, 300, null, 'WATCH_OUT', 9, 'GUILD_MASTER');

update dialogue_node set entry_order = 5 where code = 'GM_GREETING';
update dialogue_node set entry_order = 4 where code = 'GM_CHECK_IN';
update dialogue_node set entry_order = 3 where code = 'GM_REGULAR';

update dialogue_line
set text = '*studies a map of the Bork Bank with a lot of red circles* ...hm? Oh, it''s you. Ready for something big?'
where node_code = 'GM_REGULAR' and position = 1;

insert into dialogue_node (code, npc_code, entry_order, quest_code, quest_state) values
    ('GM_LEGEND',          'GUILD_MASTER', 1,    'BIG_HEIST', 'COMPLETED'),
    ('GM_HEIST_CHECK_IN',  'GUILD_MASTER', 2,    'BIG_HEIST', 'STARTED'),
    ('GM_HEIST_NOT_YET',   'GUILD_MASTER', null, null,        null),
    ('GM_HEIST_OFFER',     'GUILD_MASTER', null, null,        null),
    ('GM_HEIST_HURRY',     'GUILD_MASTER', null, null,        null),
    ('GM_HEIST_THANKS',    'GUILD_MASTER', null, null,        null);

insert into dialogue_line (node_code, position, text) values
    ('GM_LEGEND', 0,
     'The doge who emptied the Bork Bank! The whole village is talking, and nobody knows it was you. Perfect. Much legend.'),
    ('GM_LEGEND', 1,
     '*counts a very large pile of coins* Oh, hello, partner. Business has never been better. Very stonks.'),
    ('GM_HEIST_CHECK_IN', 0,
     'Well? Is the vault empty yet? The tunnel is right behind me.'),
    ('GM_HEIST_NOT_YET', 0,
     'Something big, yes. But the vault eats rookies for breakfast. Come back at level 9.'),
    ('GM_HEIST_OFFER', 0,
     'My tunnel ends right under the Bork Bank. Locked chests, traps, guards, and a banker who sleeps on the gold. Get down there, clear the vault, and keep whatever falls into your bag.'),
    ('GM_HEIST_HURRY', 0,
     'Then the vault is still full and I am still poor. Unacceptable. Go.'),
    ('GM_HEIST_THANKS', 0,
     'You actually did it! The banker is crying into his spreadsheets. Here is your share, partner. Such heist. Very wow.');

insert into dialogue_choice (node_code, position, text, quest_code, quest_state, action, next_node_code) values
    ('GM_REGULAR',        1, 'Something big, you said?',            'BIG_HEIST', 'LOCKED',    null,             'GM_HEIST_NOT_YET'),
    ('GM_REGULAR',        2, 'Something big, you said?',            'BIG_HEIST', 'AVAILABLE', 'START_QUEST',    'GM_HEIST_OFFER'),
    ('GM_LEGEND',         0, 'Stay sneaky, partner.',               null,        null,        null,             null),
    ('GM_HEIST_CHECK_IN', 0, 'Still sneaking.',                     'BIG_HEIST', 'ACTIVE',    null,             'GM_HEIST_HURRY'),
    ('GM_HEIST_CHECK_IN', 1, 'The vault is empty. Very empty.',     'BIG_HEIST', 'READY',     'COMPLETE_QUEST', 'GM_HEIST_THANKS');
