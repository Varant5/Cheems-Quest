package com.cheemsquest.domain;

import com.cheemsquest.engine.model.Stats;

final class GameRules {

    static final Stats STARTING_STATS = new Stats(65, 14, 3);
    static final String HOME_LOCATION = "CHEEMS_DOGHOUSE";
    static final String UNKNOWN_LOCATION_NAME = "???";
    static final String STARTER_WEAPON = "VERY_STICK";
    static final int RESPEC_COST_PER_POINT = 25;
    static final int DUNGEON_REST_HEAL_PERCENT = 30;
    static final int PLAYER_CRIT_PERCENT = 10;

    private GameRules() {
    }
}
