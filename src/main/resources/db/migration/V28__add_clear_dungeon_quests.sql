alter table quest add column target_dungeon_code varchar(64) references dungeon (code);

alter table quest drop constraint quest_objective_type_check;

alter table quest add constraint quest_objective_type_check
    check (objective_type in ('DEFEAT_ENEMY', 'VISIT_LOCATION', 'COLLECT_ITEM', 'CLEAR_DUNGEON'));

alter table quest drop constraint quest_target_check;

alter table quest add constraint quest_target_check check (
    (objective_type = 'DEFEAT_ENEMY') = (target_enemy_code is not null)
    and (objective_type = 'VISIT_LOCATION') = (target_location_code is not null)
    and (objective_type = 'COLLECT_ITEM') = (target_item_code is not null)
    and (objective_type = 'CLEAR_DUNGEON') = (target_dungeon_code is not null));

insert into quest (code, name, description, objective_type, target_dungeon_code, required_amount, reward_exp, reward_item_code, prerequisite_code) values
    ('DEEP_DIG', 'Much Deep, Very Dig',
     'Miners say a Doge hoards all the gold under Echo Cave. The tunnels change every time. Clear Bonk Mines once.',
     'CLEAR_DUNGEON', 'BONK_MINES', 1, 200, 'LUCKY_DICE', 'LEG_DAY');
