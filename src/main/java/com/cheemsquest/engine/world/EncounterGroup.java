package com.cheemsquest.engine.world;

import com.cheemsquest.engine.random.WeightedTable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.random.RandomGenerator;

public final class EncounterGroup {

    public static final WeightedTable<Integer> SIZES = WeightedTable.<Integer>builder()
            .add(1, 70)
            .add(2, 20)
            .add(3, 10)
            .build();

    public static final int MAX_SIZE = 3;
    public static final int FULL_GROUP_LEVEL = 3;

    private EncounterGroup() {
    }

    public static int maxSizeFor(int level) {
        return level < FULL_GROUP_LEVEL ? MAX_SIZE - 1 : MAX_SIZE;
    }

    public static <T> List<T> roll(WeightedTable<T> spawns, Predicate<T> solo, RandomGenerator rng) {
        return roll(spawns, solo, MAX_SIZE, rng);
    }

    public static <T> List<T> roll(WeightedTable<T> spawns, Predicate<T> solo, int maxSize, RandomGenerator rng) {
        if (maxSize < 1) {
            throw new IllegalArgumentException("max group size must be positive, got " + maxSize);
        }
        T leader = spawns.pick(rng);
        if (solo.test(leader)) {
            return List.of(leader);
        }
        List<T> group = new ArrayList<>(List.of(leader));
        int size = Math.min(SIZES.pick(rng), maxSize);
        WeightedTable.Builder<T> companions = WeightedTable.builder();
        spawns.entries().stream()
                .filter(entry -> !solo.test(entry.value()))
                .forEach(entry -> companions.add(entry.value(), entry.weight()));
        WeightedTable<T> table = companions.build();
        while (group.size() < size) {
            group.add(table.pick(rng));
        }
        return List.copyOf(group);
    }
}
