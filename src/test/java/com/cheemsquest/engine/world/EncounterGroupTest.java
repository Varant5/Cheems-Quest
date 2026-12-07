package com.cheemsquest.engine.world;

import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.random.WeightedTable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EncounterGroupTest {

    private static final Predicate<String> BOSS = "boss"::equals;

    private final WeightedTable<String> spawns = WeightedTable.<String>builder()
            .add("lil", 3)
            .add("karen", 1)
            .build();

    @ParameterizedTest
    @CsvSource({
            "0.0,   1",
            "0.699, 1",
            "0.7,   2",
            "0.899, 2",
            "0.9,   3",
            "0.999, 3"
    })
    void sizeFollowsSeventyTwentyTenSplit(double sizeRoll, int expected) {
        List<String> group = EncounterGroup.roll(spawns, BOSS, FixedRandom.of(0.0, sizeRoll, 0.0, 0.0));

        assertThat(group).hasSize(expected);
    }

    @Test
    void companionsAreRolledFromTheSpawnTable() {
        List<String> group = EncounterGroup.roll(spawns, BOSS, FixedRandom.of(0.9, 0.95, 0.0, 0.8));

        assertThat(group).containsExactly("karen", "lil", "karen");
    }

    @Test
    void soloLeaderFightsAloneWithoutRollingSize() {
        WeightedTable<String> tower = WeightedTable.<String>builder().add("boss", 1).build();

        assertThat(EncounterGroup.roll(tower, BOSS, FixedRandom.of(0.5))).containsExactly("boss");
    }

    @Test
    void soloEnemiesNeverJoinAGroup() {
        WeightedTable<String> mixed = WeightedTable.<String>builder()
                .add("lil", 1)
                .add("boss", 9)
                .build();

        assertThat(EncounterGroup.roll(mixed, BOSS, FixedRandom.of(0.0, 0.95, 0.99, 0.99)))
                .containsExactly("lil", "lil", "lil");
    }

    @Test
    void sizesAverageAboutOnePointFour() {
        Random random = new Random(42);
        double average = IntStream.range(0, 10_000)
                .map(i -> EncounterGroup.roll(spawns, BOSS, random).size())
                .average()
                .orElseThrow();

        assertThat(average).isBetween(1.35, 1.45);
    }

    @Test
    void lowLevelGroupsAreCappedAtTwoWithoutChangingTheRolls() {
        FixedRandom capped = FixedRandom.of(0.0, 0.95, 0.0, 0.0);

        assertThat(EncounterGroup.roll(spawns, BOSS, EncounterGroup.maxSizeFor(1), capped)).hasSize(2);
        assertThat(EncounterGroup.roll(spawns, BOSS, EncounterGroup.maxSizeFor(3), FixedRandom.of(0.0, 0.95, 0.0, 0.0)))
                .hasSize(3);
        assertThat(EncounterGroup.maxSizeFor(2)).isEqualTo(2);
        assertThatThrownBy(() -> EncounterGroup.roll(spawns, BOSS, 0, capped))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
