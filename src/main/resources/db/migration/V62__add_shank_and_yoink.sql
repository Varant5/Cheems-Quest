alter table encounter_status drop constraint encounter_status_type_check;
alter table encounter_status add constraint encounter_status_type_check
    check (type in ('POISON', 'STUN', 'DROWSY', 'BLIND', 'BLEED', 'VULNERABLE', 'SHADES', 'PUMPED', 'ROBBED'));

delete from learned_talent t
using game_character c
where t.character_id = c.id
  and c.character_class = 'ROGUE'
  and t.talent_code = 'BIG_BRAIN';
