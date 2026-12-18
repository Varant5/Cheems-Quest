package com.cheemsquest.engine.attribute;

public record Resistances(int fire, int water, int earth, int lightning) {

    public static final int MIN = -100;
    public static final int MAX = 90;
    public static final Resistances NONE = new Resistances(0, 0, 0, 0);

    public Resistances {
        for (int value : new int[]{fire, water, earth, lightning}) {
            if (value < MIN || value > MAX) {
                throw new IllegalArgumentException("resistance must be in [" + MIN + ", " + MAX + "], got " + value);
            }
        }
    }

    public int of(Element element) {
        return switch (element) {
            case FIRE -> fire;
            case WATER -> water;
            case EARTH -> earth;
            case LIGHTNING -> lightning;
        };
    }

    public static Resistances clamped(int fire, int water, int earth, int lightning) {
        return new Resistances(clamp(fire), clamp(water), clamp(earth), clamp(lightning));
    }

    public Resistances plus(Resistances other) {
        return clamped(fire + other.fire, water + other.water, earth + other.earth, lightning + other.lightning);
    }

    private static int clamp(int value) {
        return Math.max(MIN, Math.min(MAX, value));
    }
}
