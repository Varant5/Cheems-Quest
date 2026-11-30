insert into item (code, name, description, slot, rarity, bonus_max_hp, bonus_attack, bonus_defense, effect,
                  effect_power, sell_value, buy_price)
select 'LEGENDARY_BONK', 'Legendary Bonk', 'A glowing baseball bat. Much swing. Bonks like a truck.', slot, rarity,
       bonus_max_hp, bonus_attack, bonus_defense, effect, effect_power, sell_value, buy_price
from item
where code = 'LEGENDARY_BONE';

update inventory_slot set item_code = 'LEGENDARY_BONK' where item_code = 'LEGENDARY_BONE';
update enemy_loot set item_code = 'LEGENDARY_BONK' where item_code = 'LEGENDARY_BONE';
update shop_item set item_code = 'LEGENDARY_BONK' where item_code = 'LEGENDARY_BONE';
update quest set reward_item_code = 'LEGENDARY_BONK' where reward_item_code = 'LEGENDARY_BONE';
update quest set target_item_code = 'LEGENDARY_BONK' where target_item_code = 'LEGENDARY_BONE';
update exit_gate set required_item_code = 'LEGENDARY_BONK' where required_item_code = 'LEGENDARY_BONE';

delete from item where code = 'LEGENDARY_BONE';
