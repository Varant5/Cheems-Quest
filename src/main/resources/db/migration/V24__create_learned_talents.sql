create table learned_talent (
    character_id uuid        not null references game_character (id),
    talent_code  varchar(32) not null,
    primary key (character_id, talent_code)
);
