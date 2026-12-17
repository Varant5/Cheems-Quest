alter table enemy add column fire_resist int not null default 0;
alter table enemy add column water_resist int not null default 0;
alter table enemy add column earth_resist int not null default 0;
alter table enemy add column lightning_resist int not null default 0;

update enemy set water_resist = 50, lightning_resist = -25 where code = 'SOGGY_SHIBE';
update enemy set earth_resist = 25 where code = 'MOUNTAIN_GOAT_DOGE';
update enemy set earth_resist = 50, lightning_resist = 25 where code = 'GOLD_DIGGER_DOGE';
update enemy set water_resist = 50, fire_resist = -25 where code = 'SNOW_DOGE';
update enemy set fire_resist = -25, earth_resist = 25 where code = 'MUSHROOM_SHIBE';
update enemy set lightning_resist = 25 where code = 'PIXIE_DOGE';
update enemy set earth_resist = 50, lightning_resist = -25 where code = 'ARCANE_GARGOYLE';
update enemy set water_resist = 25, fire_resist = -15 where code = 'LICH_DOGE';
