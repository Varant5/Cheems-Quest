package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.attribute.Element;

public enum PassiveEffect {
    STRENGTH,
    AGILITY,
    INTELLIGENCE,
    VITALITY,
    LUCK,
    DEFENSE,
    MAGIC_DEFENSE,
    ALL_DEFENSE,
    GOLD_PERCENT,
    CRIT_PERCENT,
    EXPERIENCE_PERCENT,
    PHYSICAL_DAMAGE_PERCENT,
    MAGIC_DAMAGE_PERCENT,
    FIRE_DAMAGE_PERCENT,
    WATER_DAMAGE_PERCENT,
    EARTH_DAMAGE_PERCENT,
    LIGHTNING_DAMAGE_PERCENT,
    FIRE_RESIST,
    WATER_RESIST,
    EARTH_RESIST,
    LIGHTNING_RESIST,
    ALL_RESIST;

    public static PassiveEffect damageOf(Element element) {
        return switch (element) {
            case FIRE -> FIRE_DAMAGE_PERCENT;
            case WATER -> WATER_DAMAGE_PERCENT;
            case EARTH -> EARTH_DAMAGE_PERCENT;
            case LIGHTNING -> LIGHTNING_DAMAGE_PERCENT;
        };
    }
}
