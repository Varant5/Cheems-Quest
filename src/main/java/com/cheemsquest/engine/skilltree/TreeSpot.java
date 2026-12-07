package com.cheemsquest.engine.skilltree;

public record TreeSpot(int column, int row) {

    public TreeSpot {
        if (column < 0 || row < 0) {
            throw new IllegalArgumentException("tree spot cannot be negative, got " + column + ", " + row);
        }
    }
}
