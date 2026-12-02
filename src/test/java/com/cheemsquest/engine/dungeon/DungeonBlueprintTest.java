package com.cheemsquest.engine.dungeon;

import com.cheemsquest.engine.random.WeightedTable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DungeonBlueprintTest {

    private static final WeightedTable<RoomType> ROOMS = WeightedTable.<RoomType>builder()
            .add(RoomType.TREASURE, 1)
            .add(RoomType.FIGHT, 3)
            .build();

    private static final WeightedTable<String> ENEMIES = WeightedTable.<String>builder()
            .add("LIL_DOGE", 1)
            .build();

    @Test
    void rejectsDungeonsWithoutRoomForRestAndBoss() {
        assertThatThrownBy(() -> new DungeonBlueprint(2, 1, 2, ROOMS, ENEMIES, "BOSS"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least 3 layers");
    }

    @ParameterizedTest
    @CsvSource({"0, 2", "3, 2"})
    void rejectsInvalidWidths(int min, int max) {
        assertThatThrownBy(() -> new DungeonBlueprint(4, min, max, ROOMS, ENEMIES, "BOSS"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("width");
    }

    @Test
    void requiresFightRooms() {
        WeightedTable<RoomType> noFights = WeightedTable.<RoomType>builder().add(RoomType.TREASURE, 1).build();

        assertThatThrownBy(() -> new DungeonBlueprint(4, 1, 2, noFights, ENEMIES, "BOSS"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("FIGHT");
    }

    @Test
    void doesNotRollBossRooms() {
        WeightedTable<RoomType> withBoss = WeightedTable.<RoomType>builder()
                .add(RoomType.FIGHT, 1)
                .add(RoomType.BOSS, 1)
                .build();

        assertThatThrownBy(() -> new DungeonBlueprint(4, 1, 2, withBoss, ENEMIES, "BOSS"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("BOSS");
    }

    @Test
    void sortsTablesSoDatabaseOrderCannotChangeTheDungeon() {
        WeightedTable<String> enemies = WeightedTable.<String>builder()
                .add("SWOLE_DOGE", 1)
                .add("KAREN_DOGE", 2)
                .build();

        DungeonBlueprint blueprint = new DungeonBlueprint(4, 1, 2, ROOMS, enemies, "BOSS");

        assertThat(blueprint.roomTypes().entries()).extracting(WeightedTable.Entry::value)
                .containsExactly(RoomType.FIGHT, RoomType.TREASURE);
        assertThat(blueprint.enemies().entries()).extracting(WeightedTable.Entry::value)
                .containsExactly("KAREN_DOGE", "SWOLE_DOGE");
    }
}
