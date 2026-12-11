create table npc (
    code          varchar(64)   primary key,
    name          varchar(255)  not null,
    location_code varchar(64)   not null references location (code),
    x             numeric(5, 2) not null check (x between 0 and 100),
    y             numeric(5, 2) not null check (y between 0 and 100)
);

alter table quest add column required_level integer check (required_level > 1);
alter table quest add column reward_gold integer not null default 0 check (reward_gold >= 0);
alter table quest add column giver_npc_code varchar(64) references npc (code);

alter table quest_progress drop constraint quest_progress_status_check;
alter table quest_progress add constraint quest_progress_status_check
    check (status in ('ACTIVE', 'READY', 'COMPLETED'));

alter table exit_gate add column required_started_quest_code varchar(64) references quest (code);
alter table exit_gate drop constraint exit_gate_check;
alter table exit_gate add constraint exit_gate_check
    check (required_level is not null or required_quest_code is not null or required_item_code is not null
        or required_started_quest_code is not null);

create table dialogue_node (
    code        varchar(64) primary key,
    npc_code    varchar(64) not null references npc (code),
    entry_order integer,
    quest_code  varchar(64) references quest (code),
    quest_state varchar(16),
    unique (npc_code, entry_order),
    check ((quest_code is null) = (quest_state is null))
);

create table dialogue_line (
    node_code varchar(64)   not null references dialogue_node (code),
    position  integer       not null check (position >= 0),
    text      varchar(1000) not null,
    primary key (node_code, position)
);

create table dialogue_choice (
    node_code      varchar(64)  not null references dialogue_node (code),
    position       integer      not null check (position >= 0),
    text           varchar(255) not null,
    quest_code     varchar(64) references quest (code),
    quest_state    varchar(16),
    action         varchar(32),
    next_node_code varchar(64) references dialogue_node (code),
    primary key (node_code, position),
    check ((quest_state is null and action is null) or quest_code is not null)
);

insert into item (code, name, description, slot, rarity, key_item, sell_value) values
    ('GYM_CARD', 'Gym Card',
     'Membership card of Buff Doge Tower. Opens the stairs to the gym floors. Very gains. No refunds.',
     null, 'RARE', true, 0);

insert into npc (code, name, location_code, x, y) values
    ('OWNER', 'Owner Doge', 'BUFF_DOGE_OFFICE', 50, 74);

update quest
set description    = 'The owner of Buff Doge Tower has a problem with a certain... rascal in his basement. Talk some sense into him.',
    required_level = 4,
    reward_gold    = 150,
    reward_item_code = 'GYM_CARD',
    giver_npc_code = 'OWNER'
where code = 'LEG_DAY';

insert into exit_gate (location_code, direction, required_level, required_quest_code, required_item_code,
                       required_started_quest_code) values
    ('BUFF_DOGE_RECEPTION', 'UP',   null, null, 'GYM_CARD', null),
    ('BUFF_DOGE_RECEPTION', 'DOWN', null, null, null,       'LEG_DAY');

insert into dialogue_node (code, npc_code, entry_order, quest_code, quest_state) values
    ('OWNER_REGULAR',     'OWNER', 1,    'LEG_DAY', 'COMPLETED'),
    ('OWNER_CHECK_IN',    'OWNER', 2,    'LEG_DAY', 'STARTED'),
    ('OWNER_GREETING',    'OWNER', 3,    null,      null),
    ('OWNER_TOO_WEAK',    'OWNER', null, null,      null),
    ('OWNER_OFFER',       'OWNER', null, null,      null),
    ('OWNER_BYE',         'OWNER', null, null,      null),
    ('OWNER_GET_TO_WORK', 'OWNER', null, null,      null),
    ('OWNER_THANKS',      'OWNER', null, null,      null);

insert into dialogue_line (node_code, position, text) values
    ('OWNER_REGULAR', 0,
     'Too much of this, I need an accountant... Oh, hey there. Sorry, no time.'),
    ('OWNER_REGULAR', 1,
     'DOGE COIN IS DOWN AGAIN, AAAAH... WHAT?! Oh, it''s you. Hello, and sadly goodbye. Much bad mood.'),
    ('OWNER_CHECK_IN', 0,
     'So much paperwork... Oh, hey! So, is that problem solved yet?'),
    ('OWNER_GREETING', 0,
     '*mumbles* ...squatting in my basement, that son of a bor... Oh, good day! If you want to sign up, reception is right outside. I''m busy.'),
    ('OWNER_TOO_WEAK', 0,
     'Maybe I do. But you''re a bit too weak for me to tell you about it. Cheers, go do some reps.'),
    ('OWNER_OFFER', 0,
     'I''ve got a problem with a certain son of a bi... ahem, a certain rascal in the basement. Go talk some sense into him.'),
    ('OWNER_BYE', 0,
     'Yeah, yeah. Bye.'),
    ('OWNER_GET_TO_WORK', 0,
     'Then hustle back to work instead of wasting my time.'),
    ('OWNER_THANKS', 0,
     'Yeah, I just saw. But another one already moved in to take his place. Sigh... Well, thanks for the help. Take this, and whenever you''re bored, feel free to evict the annoying "tenants" from my basement.');

insert into dialogue_choice (node_code, position, text, quest_code, quest_state, action, next_node_code) values
    ('OWNER_REGULAR',  0, 'Sure, have a nice day.',        null,      null,        null,             null),
    ('OWNER_CHECK_IN', 0, 'Still working on it.',          'LEG_DAY', 'ACTIVE',    null,             'OWNER_GET_TO_WORK'),
    ('OWNER_CHECK_IN', 1, 'Problem solved!',               'LEG_DAY', 'READY',     'COMPLETE_QUEST', 'OWNER_THANKS'),
    ('OWNER_GREETING', 0, 'Some problem in the basement?', 'LEG_DAY', 'LOCKED',    null,             'OWNER_TOO_WEAK'),
    ('OWNER_GREETING', 1, 'Some problem in the basement?', 'LEG_DAY', 'AVAILABLE', 'START_QUEST',    'OWNER_OFFER'),
    ('OWNER_GREETING', 2, 'Okay, goodbye.',                null,      null,        null,             'OWNER_BYE');

insert into inventory_slot (id, character_id, item_code, equipped, acquired_at)
select gen_random_uuid(), p.character_id, 'GYM_CARD', false, now()
from quest_progress p
where p.quest_code = 'LEG_DAY'
  and p.status = 'COMPLETED'
  and not exists (select 1 from inventory_slot s where s.character_id = p.character_id and s.item_code = 'GYM_CARD');
