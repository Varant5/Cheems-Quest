package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.model.Combatant;

@FunctionalInterface
public interface Summoner {

    Summoner NONE = code -> {
        throw new IllegalStateException("Nobody answers the call for " + code);
    };

    Combatant summon(String enemyCode);
}
