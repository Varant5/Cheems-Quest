package com.cheemsquest.engine.model;

public record Reflection(Combatant actor, Combatant target, int damage) implements BattleEvent {
}
