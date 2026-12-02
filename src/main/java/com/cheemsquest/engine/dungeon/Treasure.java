package com.cheemsquest.engine.dungeon;

import com.cheemsquest.engine.loot.GoldDrop;
import com.cheemsquest.engine.random.Seeds;
import com.cheemsquest.engine.random.WeightedTable;

import java.util.Comparator;
import java.util.Random;

public record Treasure(String itemCode, int gold) {

    public static Treasure roll(WeightedTable<String> items, GoldDrop gold, long seed) {
        Random rng = Seeds.random(seed);
        String item = items.sorted(Comparator.naturalOrder()).pick(rng);
        return new Treasure(item, gold.roll(rng));
    }
}
