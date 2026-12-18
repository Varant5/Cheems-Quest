insert into item (code, name, description, slot, two_handed, rarity, required_class, bonus_max_hp,
                  bonus_physical_attack, bonus_magic_attack, bonus_physical_defense, bonus_magic_defense,
                  bonus_strength, bonus_agility, bonus_intelligence, bonus_luck, sell_value) values
    ('VERY_BIG_STICK', 'Very Big Stick',
     'Half a tree. Needs both paws and a lot of confidence. Much swing.',
     'WEAPON', true, 'RARE', 'WARRIOR', 0, 6, 0, 0, 0, 1, 0, 0, 0, 30);

insert into enemy_loot (enemy_code, item_code, weight) values
    ('TOWN_WATCH_DOGE',    'VERY_BIG_STICK', 1),
    ('MOUNTAIN_GOAT_DOGE', 'VERY_BIG_STICK', 1);

insert into inventory_slot (id, character_id, item_code, equipped, acquired_at)
select gen_random_uuid(), c.id, 'POT_LID',
       not exists (select 1
                   from inventory_slot s
                            join item i on i.code = s.item_code
                   where s.character_id = c.id and s.equipped and (i.two_handed or i.slot = 'OFF_HAND')),
       now()
from game_character c
where c.character_class = 'WARRIOR'
  and exists (select 1 from learned_talent t where t.character_id = c.id and t.talent_code = 'STUNNING_RESPECT')
  and not exists (select 1
                  from inventory_slot s
                           join item i on i.code = s.item_code
                  where s.character_id = c.id and i.off_hand_kind = 'SHIELD');
