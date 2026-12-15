package com.cheemsquest.engine.dungeon;

import com.cheemsquest.engine.random.Seeds;

public final class SneakCheck {

    public static final int BASE_PERCENT = 25;
    public static final int PERCENT_PER_AGILITY = 4;
    public static final int MIN_PERCENT = 20;
    public static final int MAX_PERCENT = 95;

    private SneakCheck() {
    }

    public static int chancePercent(int agility) {
        return Math.clamp(BASE_PERCENT + (long) PERCENT_PER_AGILITY * agility, MIN_PERCENT, MAX_PERCENT);
    }

    public static boolean passes(int agility, long roomSeed) {
        return Seeds.random(~roomSeed).nextInt(100) < chancePercent(agility);
    }
}
