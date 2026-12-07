package com.cheemsquest.domain;

import com.cheemsquest.engine.hero.CharacterClass;

import java.util.Map;

final class GameRules {

    static final String HOME_LOCATION = "CHEEMS_DOGHOUSE";
    static final String UNKNOWN_LOCATION_NAME = "???";
    static final Map<CharacterClass, String> STARTER_WEAPONS = Map.of(
            CharacterClass.WARRIOR, "VERY_STICK",
            CharacterClass.MAGE, "APPRENTICE_WAND",
            CharacterClass.ROGUE, "RUSTY_DAGGER");
    static final int RESPEC_COST_PER_POINT = 25;
    static final int ATTRIBUTE_RESET_COST_PER_POINT = 20;
    static final int DUNGEON_REST_HEAL_PERCENT = 30;

    private GameRules() {
    }
}
