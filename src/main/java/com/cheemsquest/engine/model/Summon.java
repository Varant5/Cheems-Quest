package com.cheemsquest.engine.model;

public record Summon(Combatant actor, Combatant summoned, String skill) implements BattleEvent {
}
