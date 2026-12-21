alter table quest add column ask_text varchar(255);
alter table quest add column offer_text varchar(1000);
alter table quest add column too_weak_text varchar(1000);
alter table quest add column in_progress_text varchar(1000);
alter table quest add column thanks_text varchar(1000);

alter table quest add constraint quest_dialogue_check
    check ((ask_text is null) = (offer_text is null)
        and (offer_text is null) = (in_progress_text is null)
        and (in_progress_text is null) = (thanks_text is null)
        and (too_weak_text is null or ask_text is not null)
        and (ask_text is null or giver_npc_code is not null));
