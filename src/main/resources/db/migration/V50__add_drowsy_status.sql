alter table encounter_status drop constraint encounter_status_type_check;

alter table encounter_status add constraint encounter_status_type_check
    check (type in ('POISON', 'STUN', 'DROWSY'));
