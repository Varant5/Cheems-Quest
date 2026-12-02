package com.cheemsquest.engine.dungeon;

import com.cheemsquest.engine.random.WeightedTable;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

class DungeonGeneratorTest {

    private static final Set<String> POOL = Set.of("KAREN_DOGE", "LIL_DOGE", "SWOLE_DOGE");

    private static final DungeonBlueprint BONK_MINES = new DungeonBlueprint(
            6, 2, 3,
            WeightedTable.<RoomType>builder()
                    .add(RoomType.FIGHT, 5)
                    .add(RoomType.ELITE, 2)
                    .add(RoomType.TREASURE, 2)
                    .add(RoomType.REST, 1)
                    .build(),
            WeightedTable.<String>builder()
                    .add("LIL_DOGE", 3)
                    .add("KAREN_DOGE", 2)
                    .add("SWOLE_DOGE", 1)
                    .build(),
            "MINE_BOSS");

    @Test
    void sameSeedBuildsTheSameDungeon() {
        assertThat(DungeonGenerator.generate(BONK_MINES, 1234L))
                .isEqualTo(DungeonGenerator.generate(BONK_MINES, 1234L));
    }

    @Test
    void differentSeedsBuildDifferentDungeons() {
        Set<DungeonLayout> layouts = LongStream.range(0, 20)
                .mapToObj(seed -> DungeonGenerator.generate(BONK_MINES, seed))
                .map(layout -> new DungeonLayout(0, layout.layers()))
                .collect(Collectors.toSet());

        assertThat(layouts).hasSizeGreaterThan(10);
    }

    @Test
    void seedFortyTwoAlwaysBuildsTheSameMines() {
        assertThat(render(DungeonGenerator.generate(BONK_MINES, 42L))).isEqualTo("""
                0-0 FIGHT [KAREN_DOGE] -> [0]
                0-1 FIGHT [LIL_DOGE] -> [1, 2]
                0-2 FIGHT [LIL_DOGE] -> [2]
                1-0 FIGHT [LIL_DOGE] -> [0]
                1-1 ELITE [KAREN_DOGE, KAREN_DOGE] -> [0, 1]
                1-2 TREASURE [] -> [2]
                2-0 FIGHT [LIL_DOGE, LIL_DOGE] -> [0, 1]
                2-1 TREASURE [] -> [1]
                2-2 FIGHT [SWOLE_DOGE, LIL_DOGE] -> [1]
                3-0 FIGHT [LIL_DOGE] -> [0]
                3-1 TREASURE [] -> [0, 1, 2]
                4-0 REST [] -> [0]
                4-1 REST [] -> [0]
                4-2 REST [] -> [0]
                5-0 BOSS [MINE_BOSS] -> []""");
    }

    @Test
    void entryOrderOfTheBlueprintDoesNotChangeTheDungeon() {
        DungeonBlueprint shuffled = new DungeonBlueprint(
                6, 2, 3,
                WeightedTable.<RoomType>builder()
                        .add(RoomType.REST, 1)
                        .add(RoomType.TREASURE, 2)
                        .add(RoomType.ELITE, 2)
                        .add(RoomType.FIGHT, 5)
                        .build(),
                WeightedTable.<String>builder()
                        .add("SWOLE_DOGE", 1)
                        .add("KAREN_DOGE", 2)
                        .add("LIL_DOGE", 3)
                        .build(),
                "MINE_BOSS");

        assertThat(DungeonGenerator.generate(shuffled, 42L)).isEqualTo(DungeonGenerator.generate(BONK_MINES, 42L));
    }

    @Test
    void shortestDungeonIsFightRestBoss() {
        DungeonBlueprint tiny = new DungeonBlueprint(3, 1, 1, BONK_MINES.roomTypes(), BONK_MINES.enemies(), "MINE_BOSS");

        DungeonLayout layout = DungeonGenerator.generate(tiny, 7L);

        assertThat(layout.layers()).extracting(layer -> layer.getFirst().type())
                .containsExactly(RoomType.FIGHT, RoomType.REST, RoomType.BOSS);
        assertThat(layout.layers()).allSatisfy(layer -> assertThat(layer).hasSize(1));
    }

    @Test
    void everySeedFollowsTheDungeonRules() {
        for (long seed = 0; seed < 1000; seed++) {
            DungeonLayout layout = DungeonGenerator.generate(BONK_MINES, seed);
            String context = "seed " + seed + "\n" + render(layout);
            List<List<Room>> layers = layout.layers();

            assertThat(layers).as(context).hasSize(6);
            assertThat(layers.subList(0, 5)).as(context)
                    .allSatisfy(layer -> assertThat(layer).hasSizeBetween(2, 3));
            assertThat(layout.entrances()).as(context).allMatch(room -> room.type() == RoomType.FIGHT);
            assertThat(layers.get(4)).as(context).allMatch(room -> room.type() == RoomType.REST);
            assertThat(layers.getLast()).as(context).containsExactly(layout.boss());
            assertThat(layout.boss().type()).as(context).isEqualTo(RoomType.BOSS);
            assertThat(layout.boss().enemies()).as(context).containsExactly("MINE_BOSS");

            for (List<Room> layer : layers) {
                for (Room room : layer) {
                    if (room.type() == RoomType.FIGHT || room.type() == RoomType.ELITE) {
                        assertThat(room.enemies()).as(context).isNotEmpty().allMatch(POOL::contains);
                    } else if (room.type() != RoomType.BOSS) {
                        assertThat(room.enemies()).as(context).isEmpty();
                    }
                    for (Room next : layout.nextRooms(room)) {
                        if (room.type() == RoomType.ELITE || room.type() == RoomType.REST) {
                            assertThat(next.type()).as(context + room.id() + " -> " + next.id())
                                    .isNotEqualTo(room.type());
                        }
                    }
                }
            }
            assertEveryRoomIsOnAPathToTheBoss(layout, context);
            assertPathsNeverCross(layout, context);
        }
    }

    @Test
    void layoutFindsRoomsById() {
        DungeonLayout layout = DungeonGenerator.generate(BONK_MINES, 42L);

        assertThat(layout.room("5-0")).contains(layout.boss());
        assertThat(layout.room("0-0")).contains(layout.entrances().getFirst());
        assertThat(layout.room("9-9")).isEmpty();
        assertThat(layout.nextRooms(layout.boss())).isEmpty();
    }

    private static void assertEveryRoomIsOnAPathToTheBoss(DungeonLayout layout, String context) {
        Set<Room> reached = new HashSet<>(layout.entrances());
        Deque<Room> queue = new ArrayDeque<>(layout.entrances());
        while (!queue.isEmpty()) {
            for (Room next : layout.nextRooms(queue.poll())) {
                if (reached.add(next)) {
                    queue.add(next);
                }
            }
        }
        assertThat(reached).as(context).containsExactlyInAnyOrderElementsOf(
                layout.layers().stream().flatMap(List::stream).toList());
        for (List<Room> layer : layout.layers().subList(0, layout.layers().size() - 1)) {
            assertThat(layer).as(context).allSatisfy(room -> assertThat(room.next()).isNotEmpty());
        }
    }

    private static void assertPathsNeverCross(DungeonLayout layout, String context) {
        for (List<Room> layer : layout.layers()) {
            for (Room a : layer) {
                for (Room b : layer) {
                    if (a.column() < b.column()) {
                        int highestFromA = a.next().stream().mapToInt(Integer::intValue).max().orElse(0);
                        int lowestFromB = b.next().stream().mapToInt(Integer::intValue).min().orElse(0);
                        assertThat(highestFromA).as(context + a.id() + " vs " + b.id())
                                .isLessThanOrEqualTo(lowestFromB);
                    }
                }
            }
        }
    }

    private static String render(DungeonLayout layout) {
        return layout.layers().stream()
                .flatMap(List::stream)
                .map(room -> room.id() + " " + room.type() + " " + room.enemies() + " -> " + room.next())
                .collect(Collectors.joining("\n"));
    }
}
