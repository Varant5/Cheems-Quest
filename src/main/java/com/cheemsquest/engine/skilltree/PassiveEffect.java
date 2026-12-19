package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Perk;

import java.util.Optional;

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
    ALL_RESIST,
    BONK_STUN_PERCENT,
    SPELL_COST_DISCOUNT_PERCENT,
    FROST_AURA_PERCENT,
    REACTION_DAMAGE_PERCENT,
    START_HIDDEN_TURNS;

    public static PassiveEffect damageOf(Element element) {
        return switch (element) {
            case FIRE -> FIRE_DAMAGE_PERCENT;
            case WATER -> WATER_DAMAGE_PERCENT;
            case EARTH -> EARTH_DAMAGE_PERCENT;
            case LIGHTNING -> LIGHTNING_DAMAGE_PERCENT;
        };
    }

    public Optional<Perk> perk() {
        return switch (this) {
            case BONK_STUN_PERCENT -> Optional.of(Perk.HOME_RUN);
            case SPELL_COST_DISCOUNT_PERCENT -> Optional.of(Perk.SPELL_DISCOUNT);
            case FROST_AURA_PERCENT -> Optional.of(Perk.FROST_AURA);
            case REACTION_DAMAGE_PERCENT -> Optional.of(Perk.REACTION_BOOST);
            default -> Optional.empty();
        };
    }
}
