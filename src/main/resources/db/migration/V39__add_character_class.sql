alter table game_character
    add column character_class varchar(16) not null default 'WARRIOR'
        check (character_class in ('WARRIOR', 'MAGE', 'ROGUE'));

alter table game_character alter column character_class drop default;
