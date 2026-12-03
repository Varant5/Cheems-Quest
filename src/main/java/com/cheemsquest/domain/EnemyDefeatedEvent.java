package com.cheemsquest.domain;

import java.util.UUID;

public record EnemyDefeatedEvent(UUID characterId, String enemyCode, String enemyName, int expReward, GameLog log,
                                 UUID dungeonRunId) {

    public EnemyDefeatedEvent(UUID characterId, String enemyCode, String enemyName, int expReward, GameLog log) {
        this(characterId, enemyCode, enemyName, expReward, log, null);
    }
}
