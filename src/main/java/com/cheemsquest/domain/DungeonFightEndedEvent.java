package com.cheemsquest.domain;

import com.cheemsquest.engine.combat.BattleStatus;

import java.util.UUID;

public record DungeonFightEndedEvent(UUID characterId, UUID runId, BattleStatus outcome, GameLog log) {
}
