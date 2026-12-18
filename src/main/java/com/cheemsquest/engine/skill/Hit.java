package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;

public record Hit(Combatant target, int damage, HitOutcome outcome, StatusEffect inflicted, Reaction reaction) {

    public Hit(Combatant target, int damage, HitOutcome outcome, StatusEffect inflicted) {
        this(target, damage, outcome, inflicted, null);
    }

    public Hit(Combatant target, int damage, HitOutcome outcome) {
        this(target, damage, outcome, null, null);
    }

    public Hit inflicting(StatusEffect effect) {
        return new Hit(target, damage, outcome, effect, reaction);
    }

    public static Hit miss(Combatant target) {
        return new Hit(target, 0, HitOutcome.MISS);
    }

    public static Hit blinded(Combatant target) {
        return new Hit(target, 0, HitOutcome.BLINDED);
    }

    public static Hit effect(Combatant target, StatusEffect effect) {
        return new Hit(target, 0, HitOutcome.EFFECT, effect);
    }
}
