create table talent_rank (
    character_id uuid        not null references game_character (id),
    talent_code  varchar(32) not null,
    rank         integer     not null check (rank between 2 and 3),
    primary key (character_id, talent_code)
);
