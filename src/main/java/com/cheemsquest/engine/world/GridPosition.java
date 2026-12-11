package com.cheemsquest.engine.world;

public record GridPosition(int x, int y, int floor) {

    public static final GridPosition ORIGIN = new GridPosition(0, 0, 0);

    public GridPosition(int x, int y) {
        this(x, y, 0);
    }
}
