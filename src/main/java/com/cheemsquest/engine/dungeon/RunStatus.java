package com.cheemsquest.engine.dungeon;

public enum RunStatus {
    ACTIVE,
    CLEARED,
    FAILED,
    ABANDONED;

    public boolean isOver() {
        return this != ACTIVE;
    }
}
