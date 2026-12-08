insert into item (code, name, description, slot, rarity, required_class, bonus_max_hp, bonus_physical_attack,
                  bonus_magic_attack, bonus_physical_defense, bonus_magic_defense, bonus_strength, bonus_agility,
                  bonus_intelligence, bonus_luck, sell_value) values
    ('LICH_PHYLACTERY',   'Lich Phylactery',
     'A cracked jar of souls from the Lich Doge. Still whispers. Crafting material.',
     null,     'EPIC',      null,   0, 0,  0, 0, 0, 0, 0, 0, 0,  60),
    ('MUCH_WOW_GRIMOIRE', 'Much Wow Grimoire',
     'The oldest book of the Forbidden Archive, rebound around a Galaxy Staff. Every page is a spell. Such wow.',
     'WEAPON', 'LEGENDARY', 'MAGE', 0, 0, 10, 0, 2, 0, 0, 3, 0, 300);

update enemy set loot_chance = 0.5 where code = 'LICH_DOGE';

insert into enemy_loot (enemy_code, item_code, weight) values
    ('LICH_DOGE', 'LICH_PHYLACTERY', 1);

insert into recipe (item_code, position) values
    ('MUCH_WOW_GRIMOIRE', 5);

insert into recipe_ingredient (recipe_code, item_code, quantity, position) values
    ('MUCH_WOW_GRIMOIRE', 'GALAXY_STAFF',    1, 1),
    ('MUCH_WOW_GRIMOIRE', 'LICH_PHYLACTERY', 1, 2),
    ('MUCH_WOW_GRIMOIRE', 'ANCIENT_PAGE',    5, 3);
