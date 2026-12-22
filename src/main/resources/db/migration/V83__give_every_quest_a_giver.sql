insert into npc (code, name, location_code, x, y) values
    ('NEIGHBOR_DOGE',    'Neighbor Doge',    'CHEEMS_DOGHOUSE', 70, 72),
    ('TRENCH_COAT_DOGE', 'Trench Coat Doge', 'WOW_FOREST',      27, 70),
    ('HERMIT_DOGE',      'Hermit Doge',      'BONK_PASS',       30, 72),
    ('MINER_DOGE',       'Miner Doge',       'ECHO_CAVE',       60, 72),
    ('DOORKEEPER_DOGE',  'Doorkeeper Doge',  'MOSSY_GLADE',     74, 44),
    ('LIBRARIAN_DOGE',   'Librarian Doge',   'WOWBRARY_HALL',   50, 62);

update quest
set giver_npc_code   = 'NEIGHBOR_DOGE',
    description      = 'The Karens next door keep asking to speak to the manager of Neighbor Doge''s doghouse. Bonk 3 Wild Karen Doges and bring peace.',
    ask_text         = 'Why so grumpy, neighbor?',
    offer_text       = 'Karens! They live right next door and they all want to speak to the manager of my doghouse. I AM the manager! Bonk 3 of them and bring back the peace. Much quiet.',
    in_progress_text = 'I can still hear them. "Excuse me, sir..." Much annoying. Keep bonking.',
    thanks_text      = 'Silence. Beautiful silence. Here, take this helmet. I found it in the trash, but it looks very stonks.'
where code = 'KAREN_PROBLEMS';

update quest
set giver_npc_code   = 'NEIGHBOR_DOGE',
    ask_text         = 'What is that smell?',
    offer_text       = 'When the wind blows from the west, something in Much Swamp smells worse than my food bowl. Go past Wow Forest and sniff it out. Very brave nose.',
    in_progress_text = 'Still smelling it. North through the forest, then west. Follow your nose.',
    thanks_text      = 'So it was a... no, do not tell me. Here, a Cheemsburger. You earned the right to eat again.'
where code = 'MYSTERY_SMELL';

update quest
set giver_npc_code   = 'TRENCH_COAT_DOGE',
    ask_text         = 'What do you collect?',
    offer_text       = 'Wigs. Karen wigs. Very fashion, much rare. Bring me 2 Karen''s Wigs and I give you something spiky. No questions.',
    in_progress_text = 'Two wigs. Not one. Not a hat. Wigs.',
    thanks_text      = '*sniffs the wigs* Authentic. Here, a Spiky Collar. Pleasure doing business. We never met.'
where code = 'WIG_HUNT';

update quest
set giver_npc_code   = 'HERMIT_DOGE',
    ask_text         = 'Who lives up on the peak?',
    offer_text       = 'Something huge. White fur, bad mood. It gets angrier when hurt, so hit it hard and do not stop. Bonk the Snow Doge and I can finally sleep.',
    in_progress_text = 'Still roaring up there. I can hear it from my cave. Very loud, much no sleep.',
    thanks_text      = 'Quiet at last. It dropped this crown on the way down. It fits you better than it fits me. Much royal.'
where code = 'YETI_HUNT';

update quest
set giver_npc_code   = 'MINER_DOGE',
    ask_text         = 'Any gold down there?',
    offer_text       = 'A Doge hoards all the gold under this cave. The tunnels change every time you go in, so do not bother drawing a map. Clear Bonk Mines once.',
    in_progress_text = 'The mines are still full of his gold. And my gold. Mostly my gold.',
    thanks_text      = 'You beat the Gold Digger? Such hero. Take these dice, they are lucky. Mostly.'
where code = 'DEEP_DIG';

update quest
set giver_npc_code   = 'DOORKEEPER_DOGE',
    ask_text         = 'How do I get a card?',
    offer_text       = 'The pixies stamp the cards. The pixies do not want to stamp. Bonk 4 Pixie Doges and one of them will stamp. Very bureaucracy.',
    in_progress_text = 'No stamp, no card. No card, no Wowbrary. Such rules.',
    thanks_text      = 'A real stamp! Here is your Library Card. Inside you whisper, please.'
where code = 'PIXIE_PAPERWORK';

update quest
set giver_npc_code   = 'LIBRARIAN_DOGE',
    description      = 'The Wowbrary is missing pages from every book. The Librarian Doge thinks the flying books ate them. Find 5 Ancient Pages.',
    ask_text         = 'Why are the books so thin?',
    offer_text       = 'Pages are missing from every book. I think the flying books ate them. Find 5 Ancient Pages, please. Quietly.',
    in_progress_text = 'Still missing pages. Chapter 3 of "Much Cooking" just ends. Very sad.',
    thanks_text      = 'Five pages! Here, take these reading glasses. You will need them for what comes next.'
where code = 'LOST_PAGES';

update quest
set giver_npc_code   = 'LIBRARIAN_DOGE',
    ask_text         = 'What is behind the Reading Room?',
    offer_text       = 'The Head Librarian. She guards the Reading Room and the purple door behind it, and she says your books are 300 years overdue. Between us... bonk her. I want her job.',
    in_progress_text = 'She is still shushing everyone. Very loud shushing.',
    thanks_text      = '*straightens tie* Head Librarian Doge. Has a nice ring. Thank you. Take this amulet, it was in her desk.'
where code = 'OVERDUE';

update quest
set giver_npc_code   = 'LIBRARIAN_DOGE',
    ask_text         = 'What is below the Forbidden Section?',
    offer_text       = 'An archive that rearranges itself on every visit. A Lich Doge reads the oldest book down there and never returns it. Clear the Forbidden Archive once.',
    in_progress_text = 'The Lich still has the book. The late fees are growing. Much interest.',
    thanks_text      = 'The oldest book! Overdue by 900 years. Here, a Doge Coin. To the moon.'
where code = 'FORBIDDEN_KNOWLEDGE';

alter table quest alter column giver_npc_code set not null;

insert into dialogue_node (code, npc_code, entry_order, quest_code, quest_state) values
    ('NEIGHBOR_GREETING',    'NEIGHBOR_DOGE',    1, null, null),
    ('TRENCH_COAT_GREETING', 'TRENCH_COAT_DOGE', 1, null, null),
    ('HERMIT_GREETING',      'HERMIT_DOGE',      1, null, null),
    ('MINER_GREETING',       'MINER_DOGE',       1, null, null),
    ('DOORKEEPER_GREETING',  'DOORKEEPER_DOGE',  1, null, null),
    ('LIBRARIAN_GREETING',   'LIBRARIAN_DOGE',   1, null, null);

insert into dialogue_line (node_code, position, text) values
    ('NEIGHBOR_GREETING', 0,
     '*peeks out of the doghouse next door* Oh, it''s you, Cheems. Much neighbor. Very hello.'),
    ('NEIGHBOR_GREETING', 1,
     '*yawns* Good nap. Bad noise. What do you want, neighbor?'),
    ('TRENCH_COAT_GREETING', 0,
     '*opens coat* Psst. Watches? Bones? Slightly used squeaky toys? No?'),
    ('HERMIT_GREETING', 0,
     'Not many doges climb this high. Sit, if you can stand the wind. Such cold.'),
    ('MINER_GREETING', 0,
     '*taps the wall with a pickaxe* Hear that? That is the sound of gold. Somebody else''s gold.'),
    ('DOORKEEPER_GREETING', 0,
     'Welcome to the Wowbrary. Card, please. No card, no books. Such rules.'),
    ('LIBRARIAN_GREETING', 0,
     '*whispers* Welcome to the Wowbrary. Please keep your bonks down. Much quiet.');

insert into dialogue_choice (node_code, position, text, quest_code, quest_state, action, next_node_code) values
    ('NEIGHBOR_GREETING',    0, 'See you, neighbor.', null, null, null, null),
    ('TRENCH_COAT_GREETING', 0, 'No thanks.',         null, null, null, null),
    ('HERMIT_GREETING',      0, 'Stay warm.',         null, null, null, null),
    ('MINER_GREETING',       0, 'Good luck digging.', null, null, null, null),
    ('DOORKEEPER_GREETING',  0, 'Bye.',               null, null, null, null),
    ('LIBRARIAN_GREETING',   0, '*whispers* Bye.',    null, null, null, null);
