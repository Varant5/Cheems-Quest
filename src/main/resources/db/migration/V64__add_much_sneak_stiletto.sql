insert into item (code, name, description, slot, rarity, required_class, bonus_max_hp, bonus_physical_attack,
                  bonus_magic_attack, bonus_physical_defense, bonus_magic_defense, bonus_strength, bonus_agility,
                  bonus_intelligence, bonus_luck, sell_value) values
    ('GOLDEN_VAULT_KEY',    'Golden Vault Key',
     'The Banker Doge''s own key to the Bork Bank vault. Opens everything, fits nowhere. Crafting material.',
     null,     'EPIC',      null,    0,  0, 0, 0, 0, 0, 0, 0, 0,  60),
    ('MUCH_SNEAK_STILETTO', 'Much Sneak Stiletto',
     'The Venom Fang reforged around the Golden Vault Key. Nobody hears it coming, everybody hears the coins leaving. Such stealth.',
     'WEAPON', 'LEGENDARY', 'ROGUE', 0, 10, 0, 1, 0, 0, 3, 0, 1, 300);

update enemy set loot_chance = 0.5 where code = 'BANKER_DOGE';

insert into enemy_loot (enemy_code, item_code, weight) values
    ('BANKER_DOGE', 'GOLDEN_VAULT_KEY', 1);

insert into recipe (item_code, position) values
    ('MUCH_SNEAK_STILETTO', 6);

insert into recipe_ingredient (recipe_code, item_code, quantity, position) values
    ('MUCH_SNEAK_STILETTO', 'VENOM_FANG',       1, 1),
    ('MUCH_SNEAK_STILETTO', 'GOLDEN_VAULT_KEY', 1, 2),
    ('MUCH_SNEAK_STILETTO', 'STOLEN_PURSE',     5, 3);
