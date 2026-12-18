package com.cheemsquest.engine.model;

public record Shock(Combatant actor, Combatant target, int damage) implements BattleEvent {
}
