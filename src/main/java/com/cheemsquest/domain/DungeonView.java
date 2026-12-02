package com.cheemsquest.domain;

import com.cheemsquest.persistence.Dungeon;

public record DungeonView(String code, String name, String description, String entranceCode, String entranceName,
                          int requiredLevel, int layers) {

    static DungeonView from(Dungeon dungeon) {
        return new DungeonView(dungeon.getCode(), dungeon.getName(), dungeon.getDescription(),
                dungeon.getEntrance().getCode(), dungeon.getEntrance().getName(),
                dungeon.getRequiredLevel(), dungeon.getLayers());
    }
}
