alter table item
    add column two_handed    boolean     not null default false,
    add column off_hand_kind varchar(16) check (off_hand_kind in ('SHIELD', 'TOME', 'ORB', 'DAGGER', 'HIDDEN_BLADE'));

alter table item add constraint item_slot_known
    check (slot in ('HEAD', 'NECK', 'BODY', 'WEAPON', 'OFF_HAND', 'GLOVES', 'BOOTS', 'RING'));
alter table item add constraint item_two_handed_weapon check (not two_handed or slot = 'WEAPON');
alter table item add constraint item_off_hand_kind
    check ((coalesce(slot, '') = 'OFF_HAND') = (off_hand_kind is not null));

create table item_passive (
    item_code varchar(64) not null references item (code),
    effect    varchar(32) not null,
    amount    integer     not null check (amount > 0),
    primary key (item_code, effect)
);

update item set two_handed = true where code in ('GOLDEN_PICKAXE', 'LEGENDARY_BONK');

insert into item (code, name, description, slot, off_hand_kind, rarity, required_class, bonus_max_hp,
                  bonus_physical_attack, bonus_magic_attack, bonus_physical_defense, bonus_magic_defense,
                  bonus_strength, bonus_agility, bonus_intelligence, bonus_luck, sell_value) values
    ('POT_LID',           'Pot Lid',
     'Borrowed from the kitchen. Goes clang. Very shield, much protecc.',
     'OFF_HAND', 'SHIELD',       'COMMON', 'WARRIOR', 0,  0, 0, 2, 1, 0, 0, 0, 0, 4),
    ('DOGHOUSE_DOOR',     'Doghouse Door',
     'Ripped off a doghouse on the mountain. Nobody was home. Such sturdy.',
     'OFF_HAND', 'SHIELD',       'RARE',   'WARRIOR', 10, 0, 0, 4, 2, 1, 0, 0, 0, 30),
    ('BEDTIME_STORYBOOK', 'Bedtime Storybook',
     'Every story ends with a fireball. Much bedtime, very boom.',
     'OFF_HAND', 'TOME',         'COMMON', 'MAGE',    0,  0, 1, 0, 1, 0, 0, 1, 0, 4),
    ('SQUEAKY_ORB',       'Squeaky Orb',
     'A glowing chew toy. Squeaks with every spell. Pixies hate it.',
     'OFF_HAND', 'ORB',          'RARE',   'MAGE',    0,  0, 3, 0, 0, 0, 0, 1, 0, 30),
    ('BUTTER_KNIFE',      'Butter Knife',
     'Not very sharp. Very confident. For the other paw.',
     'OFF_HAND', 'DAGGER',       'COMMON', 'ROGUE',   0,  1, 0, 0, 0, 0, 1, 0, 0, 4),
    ('SLEEVE_SHIV',       'Sleeve Shiv',
     'Hidden in the fur of the sleeve. Nobody sees it coming. Much surprise.',
     'OFF_HAND', 'HIDDEN_BLADE', 'RARE',   'ROGUE',   0,  2, 0, 0, 0, 0, 1, 0, 0, 30);

insert into item_passive (item_code, effect, amount) values
    ('SOGGY_RAINCOAT', 'WATER_RESIST',         10),
    ('STONKS_HELMET',  'GOLD_PERCENT',          5),
    ('SQUEAKY_ORB',    'MAGIC_DAMAGE_PERCENT',  5),
    ('SLEEVE_SHIV',    'CRIT_PERCENT',          3);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('TOWN_WATCH_DOGE',    'POT_LID',           2),
    ('SOGGY_SHIBE',        'POT_LID',           1),
    ('MOUNTAIN_GOAT_DOGE', 'DOGHOUSE_DOOR',     1),
    ('MUSHROOM_SHIBE',     'BEDTIME_STORYBOOK', 1),
    ('PIXIE_DOGE',         'SQUEAKY_ORB',       1),
    ('PICKPOCKET_SHIBE',   'BUTTER_KNIFE',      1),
    ('SOGGY_SHIBE',        'BUTTER_KNIFE',      1),
    ('CAVE_BAT_SHIBE',     'SLEEVE_SHIV',       1);
