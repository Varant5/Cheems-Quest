create table dungeon_run (
    id                uuid primary key,
    version           bigint                   not null,
    character_id      uuid                     not null references game_character (id),
    dungeon_code      varchar(64)              not null references dungeon (code),
    seed              bigint                   not null check (seed >= 0),
    generator_version integer                  not null check (generator_version >= 1),
    current_room      varchar(16),
    status            varchar(16)              not null,
    started_at        timestamp with time zone not null,
    ended_at          timestamp with time zone
);

create unique index uq_dungeon_run_active_per_character
    on dungeon_run (character_id)
    where status = 'ACTIVE';

create table dungeon_run_room (
    run_id  uuid        not null references dungeon_run (id),
    room_id varchar(16) not null,
    primary key (run_id, room_id)
);
