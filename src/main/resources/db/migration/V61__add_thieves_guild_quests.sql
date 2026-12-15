insert into item (code, name, description, slot, rarity, key_item, sell_value) values
    ('STOLEN_PURSE', 'Stolen Purse',
     'A purse with somebody else''s initials. Jingles suspiciously. Much evidence.',
     null, 'COMMON', false, 8),
    ('GUILD_TOKEN', 'Guild Token',
     'A coin with a paw print on both sides. Shows you belong in the shadows. Very member. Much exclusive.',
     null, 'RARE', true, 0);

update enemy set loot_chance = 0.5 where code = 'PICKPOCKET_SHIBE';

insert into enemy_loot (enemy_code, item_code, weight) values
    ('PICKPOCKET_SHIBE', 'STOLEN_PURSE', 5);

insert into location (code, name, description, encounter_chance) values
    ('THIEVES_DEN', 'Much Sneaky Den',
     'A cellar under the alley full of crates that belong to other doges. Candles, maps and a lot of whispering. Such secret.',
     0.0);

--   VILLAGE_ALLEY
--   -1  THIEVES_DEN
insert into location_exit (location_code, direction, target_code) values
    ('VILLAGE_ALLEY', 'DOWN', 'THIEVES_DEN'),
    ('THIEVES_DEN',   'UP',   'VILLAGE_ALLEY');

insert into exit_gate (location_code, direction, required_level, required_quest_code, required_item_code) values
    ('VILLAGE_ALLEY', 'DOWN', null, null, 'GUILD_TOKEN');

insert into exit_hotspot (location_code, direction, x, y) values
    ('VILLAGE_ALLEY', 'DOWN', 23, 72),
    ('THIEVES_DEN',   'UP',   12, 30);

insert into npc (code, name, location_code, x, y) values
    ('GUILD_MASTER', 'Guild Master Doge', 'THIEVES_DEN', 66, 38);

insert into quest (code, name, description, objective_type, target_item_code, target_enemy_code, required_amount,
                   reward_exp, reward_gold, reward_item_code, prerequisite_code, required_level, giver_npc_code) values
    ('SNEAKY_RECRUIT', 'Much Sneaky, Very Recruit',
     'The Hooded Doge wants proof that you can lift a purse. Take 3 Stolen Purses off the pickpockets in the alley and bring them to him. Do not ask whose they were.',
     'COLLECT_ITEM', 'STOLEN_PURSE', null, 3, 250, 100, 'GUILD_TOKEN', null, 8, 'HOODED_DOGE'),
    ('WATCH_OUT', 'Watch Out',
     'The Guild Master needs the town watch busy for a while. Bonk 4 Town Watch Doges, then report back in the den.',
     'DEFEAT_ENEMY', null, 'TOWN_WATCH_DOGE', 4, 300, 150, 'LUCKY_DICE', 'SNEAKY_RECRUIT', null, 'GUILD_MASTER');

update dialogue_node set entry_order = 3 where code = 'HOODED_GREETING';

update dialogue_line
set text = 'Me? Nobody. A friend of friends. Some doges in this village work in the shadows, and the shadows are hiring. Interested? Such secret.'
where node_code = 'HOODED_WHO';

insert into dialogue_node (code, npc_code, entry_order, quest_code, quest_state) values
    ('HOODED_MEMBER',       'HOODED_DOGE',  1,    'SNEAKY_RECRUIT', 'COMPLETED'),
    ('HOODED_CHECK_IN',     'HOODED_DOGE',  2,    'SNEAKY_RECRUIT', 'STARTED'),
    ('HOODED_NOT_READY',    'HOODED_DOGE',  null, null,             null),
    ('HOODED_OFFER',        'HOODED_DOGE',  null, null,             null),
    ('HOODED_KEEP_LOOKING', 'HOODED_DOGE',  null, null,             null),
    ('HOODED_WELCOME',      'HOODED_DOGE',  null, null,             null),
    ('GM_REGULAR',          'GUILD_MASTER', 1,    'WATCH_OUT',      'COMPLETED'),
    ('GM_CHECK_IN',         'GUILD_MASTER', 2,    'WATCH_OUT',      'STARTED'),
    ('GM_GREETING',         'GUILD_MASTER', 3,    null,             null),
    ('GM_OFFER',            'GUILD_MASTER', null, null,             null),
    ('GM_BYE',              'GUILD_MASTER', null, null,             null),
    ('GM_HURRY',            'GUILD_MASTER', null, null,             null),
    ('GM_THANKS',           'GUILD_MASTER', null, null,             null);

insert into dialogue_line (node_code, position, text) values
    ('HOODED_MEMBER', 0,
     'The hatch, friend. The boss is waiting downstairs. Wipe your paws, he hates footprints. Very evidence.'),
    ('HOODED_CHECK_IN', 0,
     'Psst. Over here. Got my... I mean, the purses?'),
    ('HOODED_NOT_READY', 0,
     'Ready? You still trip over your own stick. Come back when you are at least level 8. Much training.'),
    ('HOODED_OFFER', 0,
     'Good. The pickpockets in this alley are amateurs. Take 3 purses off them and bring them to me. Whose purses? Do not ask. Such rule number one.'),
    ('HOODED_KEEP_LOOKING', 0,
     'Then why are you talking to me? Purses do not steal themselves. Well, actually they do. Go.'),
    ('HOODED_WELCOME', 0,
     '*counts carefully* ...three. Very nice. Here, take this token and show it at the cellar hatch. The Guild Master wants to meet you. Welcome to the shadows.');

insert into dialogue_line (node_code, position, text) values
    ('GM_REGULAR', 0,
     'Ah, my favourite rookie. Keep your ears up. Something big is coming, and I will need fast paws. Much soon.'),
    ('GM_REGULAR', 1,
     '*studies a map with a lot of red circles* ...hm? Oh, it''s you. Nothing for you yet. Stay sneaky.'),
    ('GM_CHECK_IN', 0,
     'Well? Is the watch busy yet?'),
    ('GM_GREETING', 0,
     'So you are the one with the purses. I am the Guild Master. Nobody knows my name, and that is how I like it. Very mystery.'),
    ('GM_OFFER', 0,
     'The town watch is getting too curious. Go remind them that the night is long and their heads are soft. Bonk 4 of them and come back.'),
    ('GM_BYE', 0,
     'You never saw this place. Such amnesia.'),
    ('GM_HURRY', 0,
     'Then the watch is still watching. That is the opposite of what I asked for. Go.'),
    ('GM_THANKS', 0,
     'Ha! Half of them are in bandages, the other half are looking for the first half. Much chaos. Take your cut, rookie. We will talk again soon.');

insert into dialogue_choice (node_code, position, text, quest_code, quest_state, action, next_node_code) values
    ('HOODED_MEMBER',   0, 'On my way.',                          null,             null,        null,             null),
    ('HOODED_CHECK_IN', 0, 'Still looking.',                      'SNEAKY_RECRUIT', 'ACTIVE',    null,             'HOODED_KEEP_LOOKING'),
    ('HOODED_CHECK_IN', 1, 'Three purses, as promised.',          'SNEAKY_RECRUIT', 'READY',     'COMPLETE_QUEST', 'HOODED_WELCOME'),
    ('HOODED_WHO',      0, 'I''m ready to work in the shadows.',  'SNEAKY_RECRUIT', 'LOCKED',    null,             'HOODED_NOT_READY'),
    ('HOODED_WHO',      1, 'I''m ready to work in the shadows.',  'SNEAKY_RECRUIT', 'AVAILABLE', 'START_QUEST',    'HOODED_OFFER'),
    ('HOODED_WHO',      2, 'Not interested.',                     null,             null,        null,             'HOODED_BYE'),
    ('GM_REGULAR',      0, 'Stay sneaky, boss.',                  null,             null,        null,             null),
    ('GM_CHECK_IN',     0, 'Still on it.',                        'WATCH_OUT',      'ACTIVE',    null,             'GM_HURRY'),
    ('GM_CHECK_IN',     1, 'The watch is licking its wounds.',    'WATCH_OUT',      'READY',     'COMPLETE_QUEST', 'GM_THANKS'),
    ('GM_GREETING',     0, 'Any work for me?',                    'WATCH_OUT',      'AVAILABLE', 'START_QUEST',    'GM_OFFER'),
    ('GM_GREETING',     1, 'I was never here.',                   null,             null,        null,             'GM_BYE');
