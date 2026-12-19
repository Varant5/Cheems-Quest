package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatBonus;
import com.cheemsquest.engine.attribute.StatBonus;

public record Passive(PassiveEffect effect, int amount) {

    public Passive {
        if (effect == null) {
            throw new IllegalArgumentException("effect is required");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("passive amount must be positive, got " + amount);
        }
    }

    public static int percentOf(int amount, int percent) {
        if (amount < 0 || percent < 0) {
            throw new IllegalArgumentException("amount and percent cannot be negative, got " + amount + ", " + percent);
        }
        return (amount * percent + 99) / 100;
    }

    public StatBonus statBonus() {
        return switch (effect) {
            case STRENGTH -> attribute(Attribute.STRENGTH);
            case AGILITY -> attribute(Attribute.AGILITY);
            case INTELLIGENCE -> attribute(Attribute.INTELLIGENCE);
            case VITALITY -> attribute(Attribute.VITALITY);
            case LUCK -> attribute(Attribute.LUCK);
            case DEFENSE -> StatBonus.of(new CombatBonus(0, 0, 0, amount, 0, 0, 0));
            case MAGIC_DEFENSE -> StatBonus.of(new CombatBonus(0, 0, 0, 0, amount, 0, 0));
            case ALL_DEFENSE -> StatBonus.of(new CombatBonus(0, 0, 0, amount, amount, 0, 0));
            case CRIT_PERCENT -> StatBonus.of(new CombatBonus(0, 0, 0, 0, 0, 0, amount));
            case GOLD_PERCENT, EXPERIENCE_PERCENT, PHYSICAL_DAMAGE_PERCENT, MAGIC_DAMAGE_PERCENT, FIRE_DAMAGE_PERCENT,
                 WATER_DAMAGE_PERCENT, EARTH_DAMAGE_PERCENT, LIGHTNING_DAMAGE_PERCENT, FIRE_RESIST,
                 WATER_RESIST, EARTH_RESIST, LIGHTNING_RESIST, ALL_RESIST, BONK_STUN_PERCENT,
                 SPELL_COST_DISCOUNT_PERCENT, FROST_AURA_PERCENT, REACTION_DAMAGE_PERCENT,
                 START_HIDDEN_TURNS -> StatBonus.NONE;
        };
    }

    private StatBonus attribute(Attribute attribute) {
        return new StatBonus(Attributes.ZERO.plus(attribute, amount), CombatBonus.NONE);
    }
}
