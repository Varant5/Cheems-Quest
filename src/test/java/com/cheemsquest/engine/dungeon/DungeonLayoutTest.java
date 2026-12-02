package com.cheemsquest.engine.dungeon;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DungeonLayoutTest {

    private final DungeonLayout layout = new DungeonLayout(7L, List.of(
            List.of(room(0, 0, RoomType.FIGHT, 0), room(0, 1, RoomType.FIGHT, 0, 1)),
            List.of(room(1, 0, RoomType.TREASURE, 0), room(1, 1, RoomType.ELITE, 0)),
            List.of(room(2, 0, RoomType.REST, 0)),
            List.of(room(3, 0, RoomType.BOSS))));

    @Test
    void freshRunStartsAtTheEntrances() {
        assertThat(layout.choices(null, Set.of())).containsExactlyElementsOf(layout.entrances());
    }

    @Test
    void unclearedRoomMustBeFinishedFirst() {
        assertThat(layout.choices("0-1", Set.of())).isEmpty();
    }

    @Test
    void clearedRoomOpensItsPaths() {
        assertThat(layout.choices("0-1", Set.of("0-1"))).extracting(Room::id).containsExactly("1-0", "1-1");
    }

    @Test
    void unknownRoomIsRejected() {
        assertThatThrownBy(() -> layout.choices("7-7", Set.of("7-7")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("7-7");
    }

    @Test
    void fogHidesEverythingBeyondTheNextLayerExceptTheBoss() {
        assertThat(revealed(null)).containsExactly("0-0", "0-1", "3-0");
        assertThat(revealed("0-1")).containsExactly("0-0", "0-1", "1-0", "1-1", "3-0");
        assertThat(revealed("1-0")).containsExactly("0-0", "0-1", "1-0", "1-1", "2-0", "3-0");
    }

    private List<String> revealed(String current) {
        return layout.layers().stream()
                .flatMap(List::stream)
                .filter(room -> layout.isRevealed(room, current))
                .map(Room::id)
                .toList();
    }

    private static Room room(int layer, int column, RoomType type, Integer... next) {
        return new Room(layer, column, type, List.of(), 0L, List.of(next));
    }
}
