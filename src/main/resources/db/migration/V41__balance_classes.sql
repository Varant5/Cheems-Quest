update item set bonus_physical_attack = 1 where code = 'RUSTY_DAGGER';
update item set bonus_physical_attack = 2 where code = 'SNEAKY_DAGGER';
update item set bonus_magic_attack = 3 where code = 'STAR_WAND';

update enemy set magic_defense = 8 where code = 'BUFF_DOGE';
update enemy set magic_defense = 6 where code = 'SNOW_DOGE';
update enemy set physical_attack = 18 where code = 'MOUNTAIN_GOAT_DOGE';
