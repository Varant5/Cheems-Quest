package com.cheemsquest.engine.world;

public enum Direction {
    NORTH(0, -1, 0),
    SOUTH(0, 1, 0),
    EAST(1, 0, 0),
    WEST(-1, 0, 0),
    UP(0, 0, 1),
    DOWN(0, 0, -1);

    private final int dx;
    private final int dy;
    private final int dz;

    Direction(int dx, int dy, int dz) {
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
    }

    public GridPosition step(GridPosition from) {
        return new GridPosition(from.x() + dx, from.y() + dy, from.floor() + dz);
    }

    public boolean isVertical() {
        return dz != 0;
    }
}
