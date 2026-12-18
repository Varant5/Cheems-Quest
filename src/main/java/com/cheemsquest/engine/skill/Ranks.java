package com.cheemsquest.engine.skill;

final class Ranks {

    private Ranks() {
    }

    static double of(int rank, double... values) {
        return values[Math.clamp(rank, 1, values.length) - 1];
    }

    static int of(int rank, int... values) {
        return values[Math.clamp(rank, 1, values.length) - 1];
    }
}
