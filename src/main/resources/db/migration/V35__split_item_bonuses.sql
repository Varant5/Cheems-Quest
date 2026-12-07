alter table item rename column bonus_attack to bonus_physical_attack;
alter table item rename column bonus_defense to bonus_physical_defense;

alter table item
    add column bonus_magic_attack  integer not null default 0,
    add column bonus_magic_defense integer not null default 0,
    add column bonus_strength      integer not null default 0 check (bonus_strength >= 0),
    add column bonus_agility       integer not null default 0 check (bonus_agility >= 0),
    add column bonus_intelligence  integer not null default 0 check (bonus_intelligence >= 0),
    add column bonus_vitality      integer not null default 0 check (bonus_vitality >= 0),
    add column bonus_luck          integer not null default 0 check (bonus_luck >= 0);
