package com.cheemsquest.engine.dungeon;

public enum RoomType {
    FIGHT,
    ELITE,
    TREASURE,
    REST,
    BOSS,
    LOCKED_CHEST,
    TRAP,
    GUARD_POST;

    public boolean hasFight() {
        return this == FIGHT || this == ELITE || this == BOSS;
    }

    public boolean testsAgility() {
        return this == LOCKED_CHEST || this == TRAP || this == GUARD_POST;
    }

    public boolean hasGuards() {
        return this == LOCKED_CHEST || this == GUARD_POST;
    }
}
