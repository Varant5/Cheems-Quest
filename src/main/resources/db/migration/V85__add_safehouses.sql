alter table location add column safehouse boolean not null default false;

update location
set safehouse = true
where code in ('CHEEMS_DOGHOUSE', 'BUFF_DOGE_RECEPTION', 'MONKS_NOOK', 'VILLAGE_SQUARE');

alter table game_character add column last_safehouse_code varchar(64) references location (code);

update game_character set last_safehouse_code = 'CHEEMS_DOGHOUSE';

alter table game_character alter column last_safehouse_code set not null;
