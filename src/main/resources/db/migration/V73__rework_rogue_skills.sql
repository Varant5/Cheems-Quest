delete from learned_talent where talent_code in ('SNEAKY_NIBBLE', 'DOUBLE_NIBBLE', 'POISON_PAW', 'SMOKE_BORK');
delete from talent_rank where talent_code in ('SNEAKY_NIBBLE', 'DOUBLE_NIBBLE', 'POISON_PAW', 'SMOKE_BORK');

update learned_talent set talent_code = 'STEAL' where talent_code = 'YOINK';
update talent_rank set talent_code = 'STEAL' where talent_code = 'YOINK';

insert into inventory_slot (id, character_id, item_code, equipped, acquired_at)
select gen_random_uuid(), c.id, 'BUTTER_KNIFE',
       not exists (select 1
                   from inventory_slot s
                            join item i on i.code = s.item_code
                   where s.character_id = c.id and s.equipped and (i.two_handed or i.slot = 'OFF_HAND')),
       now()
from game_character c
where c.character_class = 'ROGUE'
  and not exists (select 1
                  from inventory_slot s
                           join item i on i.code = s.item_code
                  where s.character_id = c.id and i.off_hand_kind in ('DAGGER', 'HIDDEN_BLADE'));
