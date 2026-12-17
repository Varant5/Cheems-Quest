alter table encounter add column player_charge_skill varchar(32);
alter table encounter add column player_charge_stage int not null default 0 check (player_charge_stage >= 0);
alter table encounter add column player_charge_stored int not null default 0 check (player_charge_stored >= 0);
