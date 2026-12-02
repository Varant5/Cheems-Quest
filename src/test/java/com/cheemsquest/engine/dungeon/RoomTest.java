package com.cheemsquest.engine.dungeon;

import com.cheemsquest.engine.loot.GoldDrop;
import com.cheemsquest.engine.random.WeightedTable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

class RoomTest {

    @ParameterizedTest
    @CsvSource({
            "FIGHT, 0, 100",
            "FIGHT, 3, 130",
            "ELITE, 1, 160",
            "ELITE, 3, 180",
            "TREASURE, 2, 120",
            "BOSS, 5, 100"
    })
    void deeperRoomsAreStrongerAndElitesEvenMore(RoomType type, int layer, int expected) {
        Room room = new Room(layer, 0, type, List.of(), 0L, List.of());

        assertThat(room.powerPercent()).isEqualTo(expected);
    }

    @Test
    void treasureDependsOnlyOnTheSeed() {
        WeightedTable<String> items = WeightedTable.<String>builder()
                .add("CHEEMSBURGER", 3)
                .add("HEADLAMP_HAT", 1)
                .build();
        WeightedTable<String> reversed = WeightedTable.<String>builder()
                .add("HEADLAMP_HAT", 1)
                .add("CHEEMSBURGER", 3)
                .build();
        GoldDrop gold = new GoldDrop(15, 35);

        assertThat(Treasure.roll(items, gold, 99L)).isEqualTo(Treasure.roll(reversed, gold, 99L));
        Set<Treasure> loot = LongStream.range(0, 200)
                .mapToObj(seed -> Treasure.roll(items, gold, seed))
                .collect(Collectors.toSet());
        assertThat(loot).extracting(Treasure::itemCode).contains("CHEEMSBURGER", "HEADLAMP_HAT");
        assertThat(loot).extracting(Treasure::gold).allMatch(amount -> amount >= 15 && amount <= 35);
    }
}
