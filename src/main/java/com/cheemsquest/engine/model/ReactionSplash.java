package com.cheemsquest.engine.model;

public record ReactionSplash(Combatant actor, Combatant target, int damage, String reaction) implements BattleEvent {
}
