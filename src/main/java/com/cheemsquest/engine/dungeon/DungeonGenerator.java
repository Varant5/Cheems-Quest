package com.cheemsquest.engine.dungeon;

import com.cheemsquest.engine.random.Seeds;
import com.cheemsquest.engine.random.WeightedTable;
import com.cheemsquest.engine.world.EncounterGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

public final class DungeonGenerator {

    public static final int VERSION = 2;

    private DungeonGenerator() {
    }

    public static DungeonLayout generate(DungeonBlueprint blueprint, long seed) {
        Random rng = Seeds.random(seed);
        List<List<Draft>> layers = new ArrayList<>();
        for (int layer = 0; layer < blueprint.layers(); layer++) {
            int index = layer;
            List<Draft> current = IntStream.range(0, width(blueprint, layer, rng))
                    .mapToObj(column -> new Draft(index, column))
                    .toList();
            if (layer > 0) {
                connect(layers.getLast(), current, rng);
            }
            for (Draft room : current) {
                room.type = typeOf(blueprint, room, rng);
                room.enemies = enemiesOf(blueprint, room.type, rng);
                room.seed = rng.nextLong();
            }
            layers.add(current);
        }
        return new DungeonLayout(seed, layers.stream()
                .map(layer -> layer.stream().map(Draft::toRoom).toList())
                .toList());
    }

    private static int width(DungeonBlueprint blueprint, int layer, Random rng) {
        if (layer == blueprint.layers() - 1) {
            return 1;
        }
        return blueprint.minWidth() + rng.nextInt(blueprint.maxWidth() - blueprint.minWidth() + 1);
    }

    private static void connect(List<Draft> from, List<Draft> to, Random rng) {
        int i = 0;
        int j = 0;
        link(from.get(i), to.get(j));
        while (i < from.size() - 1 || j < to.size() - 1) {
            boolean canAdvanceFrom = i < from.size() - 1;
            boolean canAdvanceTo = j < to.size() - 1;
            if (canAdvanceFrom && canAdvanceTo) {
                switch (rng.nextInt(3)) {
                    case 0 -> i++;
                    case 1 -> j++;
                    default -> {
                        i++;
                        j++;
                    }
                }
            } else if (canAdvanceFrom) {
                i++;
            } else {
                j++;
            }
            link(from.get(i), to.get(j));
        }
    }

    private static void link(Draft from, Draft to) {
        from.next.add(to.column);
        to.parents.add(from);
    }

    private static RoomType typeOf(DungeonBlueprint blueprint, Draft room, Random rng) {
        int last = blueprint.layers() - 1;
        if (room.layer == 0) {
            return RoomType.FIGHT;
        }
        if (room.layer == last) {
            return RoomType.BOSS;
        }
        if (room.layer == last - 1) {
            return RoomType.REST;
        }
        WeightedTable.Builder<RoomType> allowed = WeightedTable.builder();
        blueprint.roomTypes().entries().stream()
                .filter(entry -> isAllowed(entry.value(), room, last))
                .forEach(entry -> allowed.add(entry.value(), entry.weight()));
        return allowed.build().pick(rng);
    }

    private static boolean isAllowed(RoomType type, Draft room, int last) {
        if (type == RoomType.REST && room.layer == last - 2) {
            return false;
        }
        boolean repeatable = type != RoomType.ELITE && type != RoomType.REST;
        return repeatable || room.parents.stream().noneMatch(parent -> parent.type == type);
    }

    private static List<String> enemiesOf(DungeonBlueprint blueprint, RoomType type, Random rng) {
        return switch (type) {
            case FIGHT, ELITE, LOCKED_CHEST, GUARD_POST -> EncounterGroup.roll(blueprint.enemies(), enemy -> false, rng);
            case BOSS -> List.of(blueprint.boss());
            case TREASURE, REST, TRAP -> List.of();
        };
    }

    private static final class Draft {

        private final int layer;
        private final int column;
        private final List<Integer> next = new ArrayList<>();
        private final List<Draft> parents = new ArrayList<>();
        private RoomType type;
        private List<String> enemies;
        private long seed;

        private Draft(int layer, int column) {
            this.layer = layer;
            this.column = column;
        }

        private Room toRoom() {
            return new Room(layer, column, type, enemies, seed, next);
        }
    }
}
