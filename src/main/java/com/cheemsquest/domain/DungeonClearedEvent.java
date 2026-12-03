package com.cheemsquest.domain;

import java.util.UUID;

public record DungeonClearedEvent(UUID characterId, String dungeonCode, GameLog log) {
}
