alter table encounter_status drop constraint encounter_status_type_check;
alter table encounter_status add constraint encounter_status_type_check
    check (type in ('POISON', 'STUN', 'DROWSY', 'BLIND', 'BLEED', 'VULNERABLE', 'SHADES', 'PUMPED'));

update enemy set max_hp = 140, physical_attack = 16, physical_defense = 5, exp_reward = 120 where code = 'BUFF_DOGE';

delete from enemy_skill where enemy_code = 'BUFF_DOGE';

insert into enemy_phase (enemy_code, phase, hp_threshold, announcement) values
    ('BUFF_DOGE', 2, 0.5, 'Buff Doge rips his shirt off! NO PAIN, NO GAIN!');

insert into enemy_skill (enemy_code, phase, skill, weight) values
    ('BUFF_DOGE', 1, 'BONK',          3),
    ('BUFF_DOGE', 1, 'FLEX',          2),
    ('BUFF_DOGE', 1, 'PROTEIN_SHAKE', 1),
    ('BUFF_DOGE', 2, 'LEG_DAY_STOMP', 2),
    ('BUFF_DOGE', 2, 'FLEX',          2),
    ('BUFF_DOGE', 2, 'BONK',          1),
    ('BUFF_DOGE', 2, 'PROTEIN_SHAKE', 1);
