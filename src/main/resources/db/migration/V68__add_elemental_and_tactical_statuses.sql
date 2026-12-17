alter table encounter_status drop constraint encounter_status_type_check;
alter table encounter_status add constraint encounter_status_type_check
    check (type in ('POISON', 'STUN', 'DROWSY', 'BLIND', 'BLEED', 'VULNERABLE', 'SHADES', 'PUMPED', 'ROBBED',
                    'BURN', 'WET', 'SLOW', 'SHOCKED', 'ARMOR_SHRED', 'MELTED', 'HIDDEN', 'PROTECTED', 'REFLECT',
                    'RAGE', 'HASTE', 'BONUS_ACTION'));
