package com.cheemsquest.persistence;

import com.cheemsquest.engine.dungeon.DungeonBlueprint;
import com.cheemsquest.engine.dungeon.RoomType;
import com.cheemsquest.engine.dungeon.Treasure;
import com.cheemsquest.engine.loot.GoldDrop;
import com.cheemsquest.engine.loot.LootTable;
import com.cheemsquest.engine.random.WeightedTable;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Entity
@Table(name = "dungeon")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Dungeon {

    @Id
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrance_code")
    private Location entrance;

    @Column(name = "required_level", nullable = false)
    private int requiredLevel;

    @Column(nullable = false)
    private int layers;

    @Column(name = "min_width", nullable = false)
    private int minWidth;

    @Column(name = "max_width", nullable = false)
    private int maxWidth;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boss_code")
    private Enemy boss;

    @ElementCollection
    @CollectionTable(name = "dungeon_room_type", joinColumns = @JoinColumn(name = "dungeon_code"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "room_type")
    @Column(name = "weight")
    private Map<RoomType, Integer> roomTypes = new EnumMap<>(RoomType.class);

    @ElementCollection
    @CollectionTable(name = "dungeon_enemy", joinColumns = @JoinColumn(name = "dungeon_code"))
    private List<SpawnEntry> enemies = new ArrayList<>();

    @Column(name = "treasure_gold_min", nullable = false)
    private int treasureGoldMin;

    @Column(name = "treasure_gold_max", nullable = false)
    private int treasureGoldMax;

    @ElementCollection
    @CollectionTable(name = "dungeon_treasure", joinColumns = @JoinColumn(name = "dungeon_code"))
    private List<LootEntry> treasure = new ArrayList<>();

    @Column(name = "material_chance", nullable = false)
    private double materialChance;

    @ElementCollection
    @CollectionTable(name = "dungeon_material", joinColumns = @JoinColumn(name = "dungeon_code"))
    @OrderBy("weight DESC")
    private List<LootEntry> materials = new ArrayList<>();

    @Column(name = "clear_exp", nullable = false)
    private int clearExp;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clear_item_code")
    private Item clearItem;

    public Optional<Item> clearItem() {
        return Optional.ofNullable(clearItem);
    }

    public LootTable<Item> materialDrops() {
        if (materials.isEmpty()) {
            return LootTable.empty();
        }
        WeightedTable.Builder<Item> drops = WeightedTable.builder();
        materials.forEach(entry -> drops.add(entry.getItem(), entry.getWeight()));
        return LootTable.of(materialChance, drops.build());
    }

    public Treasure rollTreasure(long seed) {
        WeightedTable.Builder<String> items = WeightedTable.builder();
        treasure.forEach(entry -> items.add(entry.getItem().getCode(), entry.getWeight()));
        return Treasure.roll(items.build(), new GoldDrop(treasureGoldMin, treasureGoldMax), seed);
    }

    public Item treasureItem(String itemCode) {
        return treasure.stream()
                .map(LootEntry::getItem)
                .filter(item -> item.getCode().equals(itemCode))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(itemCode + " is not in the treasure of " + code));
    }

    public DungeonBlueprint blueprint() {
        WeightedTable.Builder<RoomType> rooms = WeightedTable.builder();
        roomTypes.forEach(rooms::add);
        WeightedTable.Builder<String> pool = WeightedTable.builder();
        enemies.forEach(entry -> pool.add(entry.getEnemy().getCode(), entry.getWeight()));
        return new DungeonBlueprint(layers, minWidth, maxWidth, rooms.build(), pool.build(), boss.getCode());
    }
}
