package com.cheemsquest.engine.model;

public record ChargeBroken(Combatant actor, String skill) implements BattleEvent {
}
