alter table enemy rename column attack to physical_attack;
alter table enemy rename column defense to physical_defense;

alter table enemy
    add column magic_attack  integer not null default 0 check (magic_attack >= 0),
    add column magic_defense integer not null default 0 check (magic_defense >= 0),
    add column dodge_percent integer not null default 0 check (dodge_percent between 0 and 100),
    add column crit_percent  integer not null default 0 check (crit_percent between 0 and 100);

update enemy
set magic_attack  = physical_attack,
    magic_defense = physical_defense;

alter table enemy
    alter column magic_attack drop default,
    alter column magic_defense drop default;
