update quest set required_level = 3 where code = 'LEG_DAY';

insert into item (code, name, description, slot, rarity, required_class, bonus_max_hp, bonus_physical_attack,
                  bonus_magic_attack, bonus_physical_defense, bonus_magic_defense, bonus_strength, bonus_agility,
                  bonus_intelligence, bonus_luck, sell_value) values
    ('TINFOIL_HAT',  'Tinfoil Hat',
     'Karen swears it blocks the 5G. It does block a few spells. Very shiny, much smart.',
     'HEAD', 'COMMON', 'MAGE',  0, 0, 1, 0, 1, 0, 0, 0, 0, 6),
    ('COMFY_HOODIE', 'Comfy Hoodie',
     'Hood up, ears down. Nobody sees a doge in a hoodie. Such sneak.',
     'BODY', 'COMMON', 'ROGUE', 5, 0, 0, 0, 0, 0, 1, 0, 0, 6);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('KAREN_DOGE', 'TINFOIL_HAT',  2),
    ('LIL_DOGE',   'COMFY_HOODIE', 2);

update enemy_loot set weight = 2 where enemy_code = 'KAREN_DOGE' and item_code = 'SNEAKY_DAGGER';
update enemy_loot set weight = 2 where enemy_code = 'SOGGY_SHIBE' and item_code = 'STAR_WAND';
