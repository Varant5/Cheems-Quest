alter table location add column shopkeeper_code varchar(64);
alter table location add column shopkeeper_name varchar(255);
alter table location add column shopkeeper_greeting varchar(1000);
alter table location add constraint location_shopkeeper_check
    check ((shopkeeper_code is null) = (shopkeeper_name is null)
        and (shopkeeper_name is null) = (shopkeeper_greeting is null));

insert into location (code, name, description, encounter_chance, shopkeeper_code, shopkeeper_name, shopkeeper_greeting) values
    ('VILLAGE_SQUARE', 'Much Market Square',
     'Stalls, chickens and a fountain full of coins nobody admits to throwing. Keep paws on your purse. Very busy.',
     0.0, 'fence', 'Fence Doge',
     'Psst. Everything here fell off a cart. Many carts. Very legal. Much discount.'),
    ('VILLAGE_ALLEY', 'Very Back Alley',
     'Narrow, dark and smells like old fish. Eyes blink from every barrel. Nobody saw anything. Such quiet.',
     0.65, null, null, null);

--            VILLAGE_ALLEY ---- VILLAGE_SQUARE
--                                     |
--                               VILLAGE_GATE ---- SHADY_PATH
insert into location_exit (location_code, direction, target_code) values
    ('VILLAGE_GATE',   'NORTH', 'VILLAGE_SQUARE'),
    ('VILLAGE_SQUARE', 'SOUTH', 'VILLAGE_GATE'),
    ('VILLAGE_SQUARE', 'WEST',  'VILLAGE_ALLEY'),
    ('VILLAGE_ALLEY',  'EAST',  'VILLAGE_SQUARE');

insert into exit_hotspot (location_code, direction, x, y) values
    ('VILLAGE_GATE',   'NORTH', 34, 38),
    ('VILLAGE_SQUARE', 'SOUTH', 38, 88),
    ('VILLAGE_SQUARE', 'WEST',  6,  62),
    ('VILLAGE_ALLEY',  'EAST',  86, 86);

insert into item (code, name, description, slot, rarity, required_class, bonus_max_hp, bonus_physical_attack,
                  bonus_magic_attack, bonus_physical_defense, bonus_magic_defense, bonus_strength, bonus_agility,
                  bonus_intelligence, bonus_luck, sell_value, buy_price) values
    ('BANDIT_MASK', 'Bandit Mask',
     'Covers the eyes, not the ears. Nobody recognizes you. Much anonymous. Very fashion.',
     'HEAD', 'RARE', 'ROGUE', 5, 1, 0, 0, 1, 0, 2, 0, 1, 35, 140);

insert into shop_item (location_code, item_code) values
    ('VILLAGE_SQUARE', 'CHEEMSBURGER'),
    ('VILLAGE_SQUARE', 'LUCKY_DICE'),
    ('VILLAGE_SQUARE', 'BANDIT_MASK');

insert into scene_feature (location_code, feature, x, y) values
    ('VILLAGE_SQUARE', 'SHOP', 89, 58);

insert into enemy (code, name, max_hp, physical_attack, physical_defense, magic_attack, magic_defense,
                   dodge_percent, crit_percent, exp_reward, loot_chance, gold_min, gold_max, solo) values
    ('PICKPOCKET_SHIBE', 'Pickpocket Shibe',  60, 17,  5, 4, 7, 20, 15, 65, 0.35, 20, 35, false),
    ('TOWN_WATCH_DOGE',  'Town Watch Doge',  120, 22, 14, 4, 5,  0,  5, 80, 0.35, 15, 25, false);

insert into enemy_skill (enemy_code, skill, weight) values
    ('PICKPOCKET_SHIBE', 'SNEAKY_NIBBLE',    3),
    ('PICKPOCKET_SHIBE', 'DOUBLE_NIBBLE',    2),
    ('TOWN_WATCH_DOGE',  'BONK',             3),
    ('TOWN_WATCH_DOGE',  'STUNNING_RESPECT', 1);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('PICKPOCKET_SHIBE', 'LUCKY_DICE',    2),
    ('PICKPOCKET_SHIBE', 'DOGE_FUR',      2),
    ('PICKPOCKET_SHIBE', 'BANDIT_MASK',   1),
    ('TOWN_WATCH_DOGE',  'CHEEMSBURGER',  3),
    ('TOWN_WATCH_DOGE',  'RED_CRYSTAL',   2),
    ('TOWN_WATCH_DOGE',  'SPIKY_COLLAR',  1);

insert into location_spawn (location_code, enemy_code, weight) values
    ('VILLAGE_ALLEY', 'PICKPOCKET_SHIBE', 3),
    ('VILLAGE_ALLEY', 'TOWN_WATCH_DOGE',  2);

insert into npc (code, name, location_code, x, y) values
    ('HOODED_DOGE', 'Hooded Doge', 'VILLAGE_ALLEY', 46, 52);

insert into dialogue_node (code, npc_code, entry_order, quest_code, quest_state) values
    ('HOODED_GREETING', 'HOODED_DOGE', 1,    null, null),
    ('HOODED_WHO',      'HOODED_DOGE', null, null, null),
    ('HOODED_BYE',      'HOODED_DOGE', null, null, null);

insert into dialogue_line (node_code, position, text) values
    ('HOODED_GREETING', 0,
     'Psst. You. Yes, you with the stick. You walk like a doge who has never stolen a single snack. Much sad.'),
    ('HOODED_GREETING', 1,
     '*counts coins that look suspiciously like yours* ...Oh. Didn''t see you there. Very coincidence.'),
    ('HOODED_WHO', 0,
     'Me? Nobody. A friend of friends. Some doges in this village work in the shadows, and the shadows are hiring. Come back when you are ready. Such secret.'),
    ('HOODED_BYE', 0,
     'Mind your purse on the way out. Much advice. Very free.');

insert into dialogue_choice (node_code, position, text, quest_code, quest_state, action, next_node_code) values
    ('HOODED_GREETING', 0, 'Who are you?',      null, null, null, 'HOODED_WHO'),
    ('HOODED_GREETING', 1, 'I''ll be going.',   null, null, null, 'HOODED_BYE');
