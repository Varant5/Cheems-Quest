package com.cheemsquest.engine.progression;

public final class Progression {

    public static final int ATTRIBUTE_POINTS_PER_LEVEL = 2;

    private Progression() {
    }

    public static int experienceForLevel(int level) {
        if (level < 1) {
            throw new IllegalArgumentException("level must be at least 1, got " + level);
        }
        return 25 * level * (level - 1);
    }

    public static int skillPointsForLevel(int level) {
        if (level < 1) {
            throw new IllegalArgumentException("level must be at least 1, got " + level);
        }
        return level - 1;
    }

    public static int attributePointsForLevel(int level) {
        if (level < 1) {
            throw new IllegalArgumentException("level must be at least 1, got " + level);
        }
        return ATTRIBUTE_POINTS_PER_LEVEL * (level - 1);
    }

    public static int levelFor(int experience) {
        if (experience < 0) {
            throw new IllegalArgumentException("experience cannot be negative, got " + experience);
        }
        int level = 1;
        while (experienceForLevel(level + 1) <= experience) {
            level++;
        }
        return level;
    }
}
