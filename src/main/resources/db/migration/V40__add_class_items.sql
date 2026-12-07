alter table item
    add column required_class varchar(16) check (required_class in ('WARRIOR', 'MAGE', 'ROGUE'));

update item
set required_class = 'WARRIOR'
where code in ('VERY_STICK', 'SPIKY_STICK', 'FLUFFY_STICK', 'LEGENDARY_BONK', 'FROST_BONE', 'GOLDEN_PICKAXE');

insert into item (code, name, description, slot, rarity, required_class, bonus_max_hp, bonus_physical_attack,
                  bonus_magic_attack, bonus_physical_defense, bonus_magic_defense, bonus_strength, bonus_agility,
                  bonus_intelligence, sell_value) values
    ('APPRENTICE_WAND',   'Apprentice Wand',   'A twig with a sparkly tip. Much magic, very beginner.',          'WEAPON', 'COMMON', 'MAGE',  0, 0, 2, 0, 0, 0, 0, 0, 2),
    ('RUSTY_DAGGER',      'Rusty Dagger',      'Small, pointy, a little rusty. Perfect for sneaky nibbles.',     'WEAPON', 'COMMON', 'ROGUE', 0, 2, 0, 0, 0, 0, 1, 0, 2),
    ('STAR_WAND',         'Star Wand',         'Fished out of the swamp. Still twinkles. Wow.',                  'WEAPON', 'RARE',   'MAGE',  0, 0, 4, 0, 0, 0, 0, 1, 25),
    ('SNEAKY_DAGGER',     'Sneaky Dagger',     'Karen never noticed it was missing. Such stealth.',              'WEAPON', 'RARE',   'ROGUE', 0, 4, 0, 0, 0, 0, 1, 0, 25),
    ('COMFY_WIZARD_ROBE', 'Comfy Wizard Robe', 'Smells like goat. Blocks spells anyway.',                        'BODY',   'RARE',   'MAGE',  5, 0, 0, 0, 3, 0, 0, 1, 30),
    ('SHADOW_CLOAK',      'Shadow Cloak',      'Darker than the cave it came from. Very hide.',                  'BODY',   'RARE',   'ROGUE', 5, 0, 0, 1, 0, 0, 2, 0, 30),
    ('GALAXY_STAFF',      'Galaxy Staff',      'Frozen stars on a stick. Big brain energy.',                     'WEAPON', 'EPIC',   'MAGE',  0, 0, 7, 0, 0, 0, 0, 2, 80),
    ('VENOM_FANG',        'Venom Fang',        'The Gold Digger''s favourite toothpick. Much poison, very bite.', 'WEAPON', 'EPIC',   'ROGUE', 0, 6, 0, 0, 0, 0, 2, 0, 80);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('SOGGY_SHIBE',        'STAR_WAND',         1),
    ('KAREN_DOGE',         'SNEAKY_DAGGER',     1),
    ('MOUNTAIN_GOAT_DOGE', 'COMFY_WIZARD_ROBE', 1),
    ('CAVE_BAT_SHIBE',     'SHADOW_CLOAK',      1),
    ('SNOW_DOGE',          'GALAXY_STAFF',      2),
    ('GOLD_DIGGER_DOGE',   'VENOM_FANG',        1);

update inventory_slot s
set equipped = false
from game_character c, item i
where s.character_id = c.id
  and s.item_code = i.code
  and s.equipped
  and i.required_class is not null
  and i.required_class <> c.character_class;

insert into inventory_slot (id, character_id, item_code, equipped, acquired_at)
select gen_random_uuid(), c.id, case c.character_class when 'MAGE' then 'APPRENTICE_WAND' else 'RUSTY_DAGGER' end,
       not exists (select 1
                   from inventory_slot s
                            join item i on i.code = s.item_code
                   where s.character_id = c.id and s.equipped and i.slot = 'WEAPON'),
       now()
from game_character c
where c.character_class in ('MAGE', 'ROGUE');
