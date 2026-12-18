update item
set bonus_max_hp = 0, bonus_physical_defense = 1, bonus_magic_defense = 0
where code = 'POT_LID';

update item
set bonus_max_hp = 5, bonus_physical_defense = 1, bonus_magic_defense = 1, bonus_strength = 0
where code = 'DOGHOUSE_DOOR';

update item
set bonus_max_hp = 5, bonus_magic_attack = 0, bonus_magic_defense = 1, bonus_intelligence = 0
where code = 'BEDTIME_STORYBOOK';

update item
set bonus_magic_attack = 1, bonus_intelligence = 0
where code = 'SQUEAKY_ORB';

update enemy set fire_resist = -15 where code = 'SNOW_DOGE';
