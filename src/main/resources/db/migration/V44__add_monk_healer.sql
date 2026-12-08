alter table location add column heal_price_per_hp integer check (heal_price_per_hp > 0);

alter table scene_feature drop constraint scene_feature_feature_check;

alter table scene_feature add constraint scene_feature_feature_check
    check (feature in ('SHOP', 'WORKBENCH', 'DUNGEON', 'HEALER'));

insert into location (code, name, description, encounter_chance, heal_price_per_hp) values
    ('MONKS_NOOK', 'Monk''s Nook',
     'A quiet cell under the library. Herbs, candles and a calm Shiba monk brewing tea. Nobody bonks anybody here.',
     0.0, 2);

--   READING_ROOM
--        |
--   MONKS_NOOK
insert into location_exit (location_code, direction, target_code) values
    ('READING_ROOM', 'SOUTH', 'MONKS_NOOK'),
    ('MONKS_NOOK',   'NORTH', 'READING_ROOM');

insert into exit_hotspot (location_code, direction, x, y) values
    ('READING_ROOM', 'SOUTH', 50, 92),
    ('MONKS_NOOK',   'NORTH', 50, 40);

insert into scene_feature (location_code, feature, x, y) values
    ('MONKS_NOOK', 'HEALER', 64, 52);
