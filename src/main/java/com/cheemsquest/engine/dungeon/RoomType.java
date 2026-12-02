package com.cheemsquest.engine.dungeon;

public enum RoomType {
    FIGHT,
    ELITE,
    TREASURE,
    REST,
    BOSS;

    public boolean hasFight() {
        return this == FIGHT || this == ELITE || this == BOSS;
    }
}
