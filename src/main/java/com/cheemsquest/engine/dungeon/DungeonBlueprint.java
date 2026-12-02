package com.cheemsquest.engine.dungeon;

import com.cheemsquest.engine.random.WeightedTable;

import java.util.Comparator;
import java.util.Objects;

public record DungeonBlueprint(
        int layers,
        int minWidth,
        int maxWidth,
        WeightedTable<RoomType> roomTypes,
        WeightedTable<String> enemies,
        String boss) {

    public static final int MIN_LAYERS = 3;

    public DungeonBlueprint {
        if (layers < MIN_LAYERS) {
            throw new IllegalArgumentException("a dungeon needs at least " + MIN_LAYERS + " layers, got " + layers);
        }
        if (minWidth < 1 || maxWidth < minWidth) {
            throw new IllegalArgumentException("invalid layer width range " + minWidth + ".." + maxWidth);
        }
        Objects.requireNonNull(roomTypes, "roomTypes");
        Objects.requireNonNull(enemies, "enemies");
        Objects.requireNonNull(boss, "boss");
        if (roomTypes.entries().stream().noneMatch(entry -> entry.value() == RoomType.FIGHT)) {
            throw new IllegalArgumentException("room types must include FIGHT");
        }
        if (roomTypes.entries().stream().anyMatch(entry -> entry.value() == RoomType.BOSS)) {
            throw new IllegalArgumentException("BOSS rooms are placed by the generator, not rolled");
        }
        roomTypes = sorted(roomTypes, Comparator.naturalOrder());
        enemies = sorted(enemies, Comparator.naturalOrder());
    }

    private static <T> WeightedTable<T> sorted(WeightedTable<T> table, Comparator<? super T> order) {
        WeightedTable.Builder<T> builder = WeightedTable.builder();
        table.entries().stream()
                .sorted(Comparator.comparing(WeightedTable.Entry::value, order))
                .forEach(entry -> builder.add(entry.value(), entry.weight()));
        return builder.build();
    }
}
