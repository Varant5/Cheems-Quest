package com.cheemsquest.engine.dungeon;

import java.util.List;
import java.util.Objects;

public record Room(int layer, int column, RoomType type, List<String> enemies, long seed, List<Integer> next) {

    public static final int BASE_POWER = 100;
    public static final int POWER_PER_LAYER = 10;
    public static final int ELITE_POWER = 80;

    public Room {
        Objects.requireNonNull(type, "type");
        enemies = List.copyOf(enemies);
        next = List.copyOf(next);
    }

    public String id() {
        return layer + "-" + column;
    }

    public int powerPercent() {
        return switch (type) {
            case BOSS -> BASE_POWER;
            case ELITE -> BASE_POWER + layer * POWER_PER_LAYER + ELITE_POWER;
            case FIGHT, TREASURE, REST, LOCKED_CHEST, TRAP, GUARD_POST -> BASE_POWER + layer * POWER_PER_LAYER;
        };
    }
}
