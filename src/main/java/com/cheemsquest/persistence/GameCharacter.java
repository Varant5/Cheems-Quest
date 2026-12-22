package com.cheemsquest.persistence;

import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.attribute.Resistances;
import com.cheemsquest.engine.attribute.ScalingProfile;
import com.cheemsquest.engine.attribute.StatBonus;
import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.item.EquipmentSlot;
import com.cheemsquest.engine.item.Loadout;
import com.cheemsquest.engine.progression.Progression;
import com.cheemsquest.engine.skill.SkillType;
import com.cheemsquest.engine.skilltree.Passive;
import com.cheemsquest.engine.skilltree.PassiveEffect;
import com.cheemsquest.engine.skilltree.SkillTree;
import com.cheemsquest.engine.skilltree.Talent;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// Not named "Character" to avoid clashing with java.lang.Character.
@Entity
@Table(name = "game_character")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GameCharacter {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id")
    private Player player;

    @Column(nullable = false, length = 32)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "character_class", nullable = false, length = 16)
    private CharacterClass characterClass;

    @Column(nullable = false)
    private int level;

    @Column(nullable = false)
    private int experience;

    @Getter(AccessLevel.NONE)
    @Column(name = "alloc_strength", nullable = false)
    private int allocStrength;

    @Getter(AccessLevel.NONE)
    @Column(name = "alloc_agility", nullable = false)
    private int allocAgility;

    @Getter(AccessLevel.NONE)
    @Column(name = "alloc_intelligence", nullable = false)
    private int allocIntelligence;

    @Getter(AccessLevel.NONE)
    @Column(name = "alloc_vitality", nullable = false)
    private int allocVitality;

    @Getter(AccessLevel.NONE)
    @Column(name = "alloc_luck", nullable = false)
    private int allocLuck;

    @Column(name = "main_attribute_bonus", nullable = false)
    private int mainAttributeBonus;

    @Column(name = "current_hp", nullable = false)
    private int currentHp;

    @Column(nullable = false)
    private int gold;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_code")
    private Location location;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "last_safehouse_code")
    private Location lastSafehouse;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Getter(AccessLevel.NONE)
    @ElementCollection
    @CollectionTable(name = "visited_location", joinColumns = @JoinColumn(name = "character_id"))
    @Column(name = "location_code")
    private Set<String> visitedLocations = new HashSet<>();

    @Getter(AccessLevel.NONE)
    @ElementCollection
    @CollectionTable(name = "learned_talent", joinColumns = @JoinColumn(name = "character_id"))
    @Column(name = "talent_code")
    @Enumerated(EnumType.STRING)
    private Set<Talent> learnedTalents = new HashSet<>();

    @Getter(AccessLevel.NONE)
    @ElementCollection
    @CollectionTable(name = "talent_rank", joinColumns = @JoinColumn(name = "character_id"))
    @MapKeyColumn(name = "talent_code")
    @MapKeyEnumerated(EnumType.STRING)
    @Column(name = "rank")
    private Map<Talent, Integer> talentRanks = new HashMap<>();

    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("acquiredAt")
    private List<InventorySlot> inventory = new ArrayList<>();

    public GameCharacter(Player player, String name, CharacterClass characterClass, Location startLocation) {
        this.player = player;
        this.name = name;
        this.characterClass = Objects.requireNonNull(characterClass, "characterClass");
        this.level = 1;
        this.experience = 0;
        this.location = startLocation;
        this.lastSafehouse = startLocation;
        this.createdAt = Instant.now();
        if (startLocation != null) {
            visitedLocations.add(startLocation.getCode());
        }
        this.currentHp = stats().maxHp();
    }

    public Set<String> visitedLocationCodes() {
        return Set.copyOf(visitedLocations);
    }

    public SkillTree skillTree() {
        return characterClass.skillTree();
    }

    public ScalingProfile profile() {
        return characterClass.profile();
    }

    public Attributes allocatedAttributes() {
        return new Attributes(allocStrength, allocAgility, allocIntelligence, allocVitality, allocLuck);
    }

    public Attributes baseAttributes() {
        return profile().startingAttributes()
                .plus(allocatedAttributes())
                .plus(profile().mainAttribute(), mainAttributeBonus);
    }

    public Attributes attributes() {
        return baseAttributes().plus(bonuses().attributes());
    }

    public int luckRewardPercent() {
        return ScalingProfile.luckRewardPercent(attributes().luck());
    }

    public StatBonus bonuses() {
        return equipmentBonus().plus(skillTree().statBonus(learnedTalents()));
    }

    public int attributePoints() {
        return Progression.attributePointsForLevel(level) - allocatedAttributes().total();
    }

    public void allocate(Attributes points) {
        int available = attributePoints();
        if (points.total() < 1 || points.total() > available) {
            throw new IllegalArgumentException("cannot allocate " + points.total() + " points with " + available);
        }
        int maxHpBefore = stats().maxHp();
        allocStrength += points.strength();
        allocAgility += points.agility();
        allocIntelligence += points.intelligence();
        allocVitality += points.vitality();
        allocLuck += points.luck();
        currentHp += stats().maxHp() - maxHpBefore;
    }

    public int forgetAttributes() {
        int forgotten = allocatedAttributes().total();
        allocStrength = 0;
        allocAgility = 0;
        allocIntelligence = 0;
        allocVitality = 0;
        allocLuck = 0;
        clampHp();
        return forgotten;
    }

    public Attribute mainAttribute() {
        return profile().mainAttribute();
    }

    public StatBonus equipmentBonus() {
        return equippedItems()
                .map(item -> item.passives().stream()
                        .map(Passive::statBonus)
                        .reduce(item.bonus(), StatBonus::plus))
                .reduce(StatBonus.NONE, StatBonus::plus);
    }

    public CombatStats stats() {
        return profile().combatStats(attributes(), bonuses().combat()).withResistances(resistances());
    }

    public Resistances resistances() {
        int all = percentBonus(PassiveEffect.ALL_RESIST);
        return Resistances.clamped(all + percentBonus(PassiveEffect.FIRE_RESIST),
                all + percentBonus(PassiveEffect.WATER_RESIST), all + percentBonus(PassiveEffect.EARTH_RESIST),
                all + percentBonus(PassiveEffect.LIGHTNING_RESIST));
    }

    public Loadout loadout() {
        boolean twoHanded = equippedIn(EquipmentSlot.WEAPON).map(Item::isTwoHanded).orElse(false);
        Set<Element> elements = EnumSet.noneOf(Element.class);
        equippedIn(EquipmentSlot.WEAPON).ifPresent(item -> elements.addAll(item.elements()));
        equippedIn(EquipmentSlot.OFF_HAND).ifPresent(item -> elements.addAll(item.elements()));
        return new Loadout(twoHanded, equippedIn(EquipmentSlot.OFF_HAND).flatMap(Item::offHandKind), elements);
    }

    private Stream<Item> equippedItems() {
        return inventory.stream().filter(InventorySlot::isEquipped).map(InventorySlot::getItem);
    }

    private Optional<Item> equippedIn(EquipmentSlot slot) {
        return equippedItems().filter(item -> item.getSlot() == slot).findFirst();
    }

    public Set<Talent> learnedTalents() {
        return learnedTalents.isEmpty() ? EnumSet.noneOf(Talent.class) : EnumSet.copyOf(learnedTalents);
    }

    public int skillPoints() {
        return skillTree().availablePoints(level, learnedTalents(), talentRanks());
    }

    public int percentBonus(PassiveEffect effect) {
        int gear = equippedItems()
                .flatMap(item -> item.passives().stream())
                .filter(passive -> passive.effect() == effect)
                .mapToInt(Passive::amount)
                .sum();
        return skillTree().percentBonus(effect, learnedTalents()) + gear;
    }

    public boolean knows(Talent talent) {
        return skillTree().learnedWithRoot(learnedTalents()).contains(talent);
    }

    public boolean knows(SkillType skill) {
        return skill.isPlayerSkill() && Talent.forSkill(skill).map(this::knows).orElse(false);
    }

    public int spentSkillPoints() {
        return skillTree().spentPoints(learnedTalents(), talentRanks());
    }

    public int forgetTalents() {
        int forgotten = spentSkillPoints();
        learnedTalents.clear();
        talentRanks.clear();
        clampHp();
        return forgotten;
    }

    public void spendGold(int amount) {
        if (amount < 0 || amount > gold) {
            throw new IllegalArgumentException("cannot spend " + amount + " gold with " + gold);
        }
        gold -= amount;
    }

    public void learn(Talent talent) {
        if (!skillTree().canLearn(talent, level, learnedTalents(), talentRanks())) {
            throw new IllegalArgumentException(name + " cannot learn " + talent + " now");
        }
        learnedTalents.add(talent);
    }

    public Map<Talent, Integer> talentRanks() {
        return talentRanks.isEmpty() ? new EnumMap<>(Talent.class) : new EnumMap<>(talentRanks);
    }

    public int rankOf(Talent talent) {
        return skillTree().rank(talent, learnedTalents(), talentRanks());
    }

    public Map<String, Integer> skillRanks() {
        Map<String, Integer> ranks = new HashMap<>();
        talentRanks.forEach((talent, rank) -> ranks.put(talent.name(), rank));
        return ranks;
    }

    public void upgrade(Talent talent) {
        if (!skillTree().canUpgrade(talent, level, learnedTalents(), talentRanks())) {
            throw new IllegalArgumentException(name + " cannot upgrade " + talent + " now");
        }
        talentRanks.put(talent, rankOf(talent) + 1);
    }

    public List<InventorySlot> getInventory() {
        return List.copyOf(inventory);
    }

    public Set<String> itemCodes() {
        return inventory.stream().map(slot -> slot.getItem().getCode()).collect(Collectors.toSet());
    }

    public Optional<InventorySlot> inventorySlot(UUID slotId) {
        return inventory.stream().filter(slot -> slotId.equals(slot.getId())).findFirst();
    }

    public InventorySlot addItem(Item item) {
        InventorySlot slot = new InventorySlot(this, item);
        inventory.add(slot);
        return slot;
    }

    public List<InventorySlot> unequippedCopies(String itemCode) {
        return inventory.stream()
                .filter(slot -> !slot.isEquipped() && slot.getItem().getCode().equals(itemCode))
                .toList();
    }

    public int sell(String itemCode, int quantity) {
        List<InventorySlot> copies = unequippedCopies(itemCode);
        if (quantity < 1 || quantity > copies.size()) {
            throw new IllegalArgumentException("cannot sell " + quantity + " of " + itemCode + ", "
                    + copies.size() + " unequipped");
        }
        List<InventorySlot> sold = copies.subList(copies.size() - quantity, copies.size());
        int earned = sold.getFirst().getItem().getSellValue() * quantity;
        inventory.removeAll(sold);
        gold += earned;
        return earned;
    }

    public void consume(String itemCode, int quantity) {
        List<InventorySlot> copies = unequippedCopies(itemCode);
        if (quantity < 1 || quantity > copies.size()) {
            throw new IllegalArgumentException("cannot consume " + quantity + " of " + itemCode + ", "
                    + copies.size() + " unequipped");
        }
        inventory.removeAll(copies.subList(copies.size() - quantity, copies.size()));
    }

    public void removeItem(InventorySlot slot) {
        requireOwned(slot);
        inventory.remove(slot);
    }

    public void addGold(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("gold gain cannot be negative, got " + amount);
        }
        gold += amount;
    }

    public int buy(Item item, int quantity) {
        int price = item.buyPrice()
                .orElseThrow(() -> new IllegalArgumentException(item.getCode() + " is not for sale"));
        int total = price * quantity;
        if (quantity < 1 || total > gold) {
            throw new IllegalArgumentException("cannot buy " + quantity + " of " + item.getCode() + " with " + gold + " gold");
        }
        gold -= total;
        for (int i = 0; i < quantity; i++) {
            addItem(item);
        }
        return total;
    }

    public int use(InventorySlot slot) {
        requireOwned(slot);
        Item item = slot.getItem();
        if (!item.isConsumable()) {
            throw new IllegalArgumentException(item.getCode() + " is not consumable");
        }
        int effect = switch (item.getEffect()) {
            case HEAL -> {
                int before = currentHp;
                currentHp = Math.min(stats().maxHp(), currentHp + item.getEffectPower());
                yield currentHp - before;
            }
            case PERMANENT_MAIN_ATTRIBUTE -> {
                mainAttributeBonus += item.getEffectPower();
                yield item.getEffectPower();
            }
            case GUARANTEED_CRIT, RESTORE_MANA, RESTORE_STAMINA ->
                    throw new IllegalArgumentException(item.getCode() + " only works in a fight");
        };
        inventory.remove(slot);
        return effect;
    }

    public void equip(InventorySlot slot) {
        requireOwned(slot);
        if (!slot.getItem().isEquipment()) {
            throw new IllegalArgumentException(slot.getItem().getCode() + " cannot be equipped");
        }
        if (!slot.getItem().usableBy(characterClass)) {
            throw new IllegalArgumentException(slot.getItem().getCode() + " is not for " + characterClass);
        }
        Item item = slot.getItem();
        inventory.stream()
                .filter(other -> other != slot && other.isEquipped() && clashes(item, other.getItem()))
                .forEach(InventorySlot::unequip);
        slot.equip();
        clampHp();
    }

    private static boolean clashes(Item worn, Item other) {
        return worn.getSlot() == other.getSlot() || needsBothPaws(worn, other) || needsBothPaws(other, worn);
    }

    private static boolean needsBothPaws(Item weapon, Item offHand) {
        return weapon.isTwoHanded() && offHand.getSlot() == EquipmentSlot.OFF_HAND;
    }

    public void unequip(InventorySlot slot) {
        requireOwned(slot);
        slot.unequip();
        clampHp();
    }

    public void moveTo(Location destination) {
        this.location = destination;
        visitedLocations.add(destination.getCode());
        if (destination.isSafehouse()) {
            this.lastSafehouse = destination;
        }
    }

    public void updateHp(int hp) {
        int maxHp = stats().maxHp();
        if (hp < 0 || hp > maxHp) {
            throw new IllegalArgumentException("hp must be in [0, " + maxHp + "], got " + hp);
        }
        this.currentHp = hp;
    }

    public void restoreHp() {
        this.currentHp = stats().maxHp();
    }

    public Location respawn() {
        moveTo(lastSafehouse);
        restoreHp();
        return lastSafehouse;
    }

    public int gainExperience(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("experience gain cannot be negative, got " + amount);
        }
        int previousLevel = level;
        experience += amount;
        level = Progression.levelFor(experience);

        int levelsGained = level - previousLevel;
        if (levelsGained > 0) {
            restoreHp();
        }
        return levelsGained;
    }

    public int experienceForNextLevel() {
        return Progression.experienceForLevel(level + 1);
    }

    private void clampHp() {
        currentHp = Math.min(currentHp, stats().maxHp());
    }

    private void requireOwned(InventorySlot slot) {
        if (!inventory.contains(slot)) {
            throw new IllegalArgumentException("item " + slot.getId() + " does not belong to " + name);
        }
    }
}
