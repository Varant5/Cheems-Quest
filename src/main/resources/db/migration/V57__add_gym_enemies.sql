alter table encounter_status drop constraint encounter_status_type_check;
alter table encounter_status add constraint encounter_status_type_check
    check (type in ('POISON', 'STUN', 'DROWSY', 'BLIND', 'BLEED', 'VULNERABLE', 'SHADES'));

create table encounter_cooldown (
    encounter_id uuid        not null references encounter (id),
    combatant    integer     not null check (combatant >= -1),
    skill        varchar(32) not null,
    turns        integer     not null check (turns > 0),
    primary key (encounter_id, combatant, skill)
);

alter table encounter add column summon_used boolean not null default false;

insert into enemy (code, name, max_hp, physical_attack, physical_defense, magic_attack, magic_defense,
                   dodge_percent, crit_percent, exp_reward, loot_chance, gold_min, gold_max, solo) values
    ('FITNESS_DOGE',         'Fitness Doge',          70, 18, 4,  6, 3, 15, 5, 45, 0.30, 10, 18, false),
    ('INFLUENCER_DOGE',      'Influencer Doge',       45, 10, 3, 10, 6, 10, 5, 45, 0.30, 15, 25, false),
    ('NEW_YEAR_NEW_ME_DOGE', 'New Year New Me Doge',  40, 14, 2,  4, 1,  0, 5, 30, 0.25,  5, 10, false),
    ('UPPERPART_DOGE',       'Upperpart Doge',       160, 24, 9,  5, 2,  0, 5, 70, 0.35, 18, 28, true);

insert into enemy_skill (enemy_code, skill, weight) values
    ('FITNESS_DOGE',         'BONK',           3),
    ('FITNESS_DOGE',         'BITE',           1),
    ('FITNESS_DOGE',         'QUICK_STEPS',    2),
    ('INFLUENCER_DOGE',      'FLASHING_LIGHT', 2),
    ('INFLUENCER_DOGE',      'FAME',           2),
    ('INFLUENCER_DOGE',      'BORK_BOLT',      2),
    ('NEW_YEAR_NEW_ME_DOGE', 'CARNET_TOSS',    3),
    ('NEW_YEAR_NEW_ME_DOGE', 'BONK',           1),
    ('UPPERPART_DOGE',       'HAMMERFIST',     2),
    ('UPPERPART_DOGE',       'BONK',           3);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('FITNESS_DOGE',         'CHEEMSBURGER',  3),
    ('FITNESS_DOGE',         'DOGE_FUR',      2),
    ('FITNESS_DOGE',         'GREEN_CRYSTAL', 1),
    ('INFLUENCER_DOGE',      'LUCKY_DICE',    2),
    ('INFLUENCER_DOGE',      'BLUE_CRYSTAL',  2),
    ('INFLUENCER_DOGE',      'SPIKY_COLLAR',  1),
    ('NEW_YEAR_NEW_ME_DOGE', 'CHEEMSBURGER',  2),
    ('NEW_YEAR_NEW_ME_DOGE', 'DOGE_FUR',      2),
    ('UPPERPART_DOGE',       'RED_CRYSTAL',   3),
    ('UPPERPART_DOGE',       'SPIKY_COLLAR',  2),
    ('UPPERPART_DOGE',       'BUFF_HARNESS',  1);

update location set encounter_chance = 0.6 where code = 'BUFF_DOGE_FITNESS';
update location set encounter_chance = 0.7 where code = 'BUFF_DOGE_WEIGHT_ROOM';

insert into location_spawn (location_code, enemy_code, weight) values
    ('BUFF_DOGE_FITNESS',     'FITNESS_DOGE',    3),
    ('BUFF_DOGE_FITNESS',     'INFLUENCER_DOGE', 2),
    ('BUFF_DOGE_WEIGHT_ROOM', 'UPPERPART_DOGE',  3),
    ('BUFF_DOGE_WEIGHT_ROOM', 'INFLUENCER_DOGE', 1);
