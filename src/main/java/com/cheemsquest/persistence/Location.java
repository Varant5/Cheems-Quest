package com.cheemsquest.persistence;

import com.cheemsquest.engine.world.Direction;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.OneToMany;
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
@Table(name = "location")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Location {

    @Id
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(name = "encounter_chance", nullable = false)
    private double encounterChance;

    @ManyToMany
    @JoinTable(
            name = "location_exit",
            joinColumns = @JoinColumn(name = "location_code"),
            inverseJoinColumns = @JoinColumn(name = "target_code"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "direction")
    private Map<Direction, Location> exits = new EnumMap<>(Direction.class);

    @Column(nullable = false)
    private boolean workbench;

    @Getter(AccessLevel.NONE)
    @Column(name = "heal_price_per_hp")
    private Integer healPricePerHp;

    @Getter(AccessLevel.NONE)
    @Column(name = "rest_spot", nullable = false)
    private boolean restSpot;

    @Getter(AccessLevel.NONE)
    @Column(nullable = false)
    private boolean safehouse;

    @Getter(AccessLevel.NONE)
    @Embedded
    private Shopkeeper shopkeeper;

    @ElementCollection
    @CollectionTable(name = "exit_gate", joinColumns = @JoinColumn(name = "location_code"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "direction")
    private Map<Direction, ExitGate> gates = new EnumMap<>(Direction.class);

    @ElementCollection
    @CollectionTable(name = "exit_hotspot", joinColumns = @JoinColumn(name = "location_code"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "direction")
    private Map<Direction, ScenePoint> hotspots = new EnumMap<>(Direction.class);

    @ElementCollection
    @CollectionTable(name = "scene_feature", joinColumns = @JoinColumn(name = "location_code"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "feature")
    private Map<SceneFeature, ScenePoint> features = new EnumMap<>(SceneFeature.class);

    @ElementCollection
    @CollectionTable(name = "location_spawn", joinColumns = @JoinColumn(name = "location_code"))
    @OrderBy("weight DESC")
    private List<SpawnEntry> spawns = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "shop_item",
            joinColumns = @JoinColumn(name = "location_code"),
            inverseJoinColumns = @JoinColumn(name = "item_code"))
    @OrderBy("buyPrice, code")
    private List<Item> shopItems = new ArrayList<>();

    @OneToMany(mappedBy = "location")
    @OrderBy("code")
    private List<Npc> npcs = new ArrayList<>();

    public Optional<Location> exit(Direction direction) {
        return Optional.ofNullable(exits.get(direction));
    }

    public Optional<ScenePoint> hotspot(Direction direction) {
        return Optional.ofNullable(hotspots.get(direction));
    }

    public Optional<ExitGate> gate(Direction direction) {
        return Optional.ofNullable(gates.get(direction));
    }

    public boolean hasWorkbench() {
        return workbench;
    }

    public Optional<Integer> healPricePerHp() {
        return Optional.ofNullable(healPricePerHp);
    }

    public boolean isRestSpot() {
        return restSpot;
    }

    public boolean isSafehouse() {
        return safehouse;
    }

    public boolean hasShop() {
        return !shopItems.isEmpty();
    }

    public Optional<Shopkeeper> shopkeeper() {
        return Optional.ofNullable(shopkeeper);
    }

    public Optional<Item> shopItem(String itemCode) {
        return shopItems.stream().filter(item -> item.getCode().equals(itemCode)).findFirst();
    }

    public boolean isSafe() {
        return encounterChance == 0.0 || spawns.isEmpty();
    }
}
