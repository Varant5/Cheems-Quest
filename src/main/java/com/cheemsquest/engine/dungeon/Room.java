package com.cheemsquest.engine.dungeon;

import java.util.List;
import java.util.Objects;

public record Room(int layer, int column, RoomType type, List<String> enemies, long seed, List<Integer> next) {

    public Room {
        Objects.requireNonNull(type, "type");
        enemies = List.copyOf(enemies);
        next = List.copyOf(next);
    }

    public String id() {
        return layer + "-" + column;
    }
}
