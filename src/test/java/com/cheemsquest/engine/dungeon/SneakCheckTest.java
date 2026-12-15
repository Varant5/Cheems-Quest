package com.cheemsquest.engine.dungeon;

import com.cheemsquest.engine.random.WeightedTable;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

class SneakCheckTest {

    private static final DungeonBlueprint VAULT = new DungeonBlueprint(
            6, 2, 3,
            WeightedTable.<RoomType>builder()
                    .add(RoomType.FIGHT, 3)
                    .add(RoomType.LOCKED_CHEST, 2)
                    .add(RoomType.TRAP, 2)
                    .add(RoomType.GUARD_POST, 3)
                    .build(),
            WeightedTable.<String>builder()
                    .add("TOWN_WATCH_DOGE", 3)
                    .add("PICKPOCKET_SHIBE", 2)
                    .build(),
            "BANKER_DOGE");

    @Test
    void agilityRaisesTheChanceWithinBounds() {
        assertThat(SneakCheck.chancePercent(0)).isEqualTo(25);
        assertThat(SneakCheck.chancePercent(3)).isEqualTo(37);
        assertThat(SneakCheck.chancePercent(15)).isEqualTo(85);
        assertThat(SneakCheck.chancePercent(30)).isEqualTo(95);
        assertThat(SneakCheck.chancePercent(-5)).isEqualTo(20);
    }

    @Test
    void theRoomSeedDecidesSoRetryingChangesNothing() {
        assertThat(SneakCheck.passes(10, 42L)).isEqualTo(SneakCheck.passes(10, 42L));
    }

    @Test
    void passRateFollowsTheChance() {
        long nimble = LongStream.range(0, 10_000).filter(seed -> SneakCheck.passes(15, seed)).count();
        long clumsy = LongStream.range(0, 10_000).filter(seed -> SneakCheck.passes(2, seed)).count();

        assertThat(nimble).isBetween(8_300L, 8_700L);
        assertThat(clumsy).isBetween(3_100L, 3_500L);
    }

    @Test
    void guardsWaitInChestAndGuardRoomsButNotInTraps() {
        List<Room> rooms = LongStream.range(0, 50)
                .mapToObj(seed -> DungeonGenerator.generate(VAULT, seed))
                .flatMap(layout -> layout.layers().stream().flatMap(List::stream))
                .toList();

        assertThat(rooms).filteredOn(room -> room.type().hasGuards()).isNotEmpty()
                .allSatisfy(room -> assertThat(room.enemies()).isNotEmpty());
        assertThat(rooms).filteredOn(room -> room.type() == RoomType.TRAP).isNotEmpty()
                .allSatisfy(room -> assertThat(room.enemies()).isEmpty());
        assertThat(rooms).filteredOn(room -> room.type().testsAgility())
                .allSatisfy(room -> assertThat(room.powerPercent()).isEqualTo(100 + room.layer() * 10));
    }
}
