package com.cheemsquest.persistence;

import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatBonus;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.attribute.StatBonus;
import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.item.EquipmentSlot;
import com.cheemsquest.engine.item.ItemEffect;
import com.cheemsquest.engine.item.OffHandKind;
import com.cheemsquest.engine.item.Rarity;
import com.cheemsquest.engine.skilltree.Passive;
import com.cheemsquest.engine.skilltree.PassiveEffect;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "item")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Item {

    @Id
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private EquipmentSlot slot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Rarity rarity;

    @Column(name = "bonus_max_hp", nullable = false)
    private int bonusMaxHp;

    @Column(name = "bonus_physical_attack", nullable = false)
    private int bonusPhysicalAttack;

    @Column(name = "bonus_magic_attack", nullable = false)
    private int bonusMagicAttack;

    @Column(name = "bonus_physical_defense", nullable = false)
    private int bonusPhysicalDefense;

    @Column(name = "bonus_magic_defense", nullable = false)
    private int bonusMagicDefense;

    @Column(name = "bonus_strength", nullable = false)
    private int bonusStrength;

    @Column(name = "bonus_agility", nullable = false)
    private int bonusAgility;

    @Column(name = "bonus_intelligence", nullable = false)
    private int bonusIntelligence;

    @Column(name = "bonus_vitality", nullable = false)
    private int bonusVitality;

    @Column(name = "bonus_luck", nullable = false)
    private int bonusLuck;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private ItemEffect effect;

    @Column(name = "effect_power", nullable = false)
    private int effectPower;

    @Column(name = "sell_value", nullable = false)
    private int sellValue;

    @Getter(AccessLevel.NONE)
    @Column(name = "buy_price")
    private Integer buyPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "required_class", length = 16)
    private CharacterClass requiredClass;

    @Column(name = "key_item", nullable = false)
    private boolean keyItem;

    @Column(name = "two_handed", nullable = false)
    private boolean twoHanded;

    @Enumerated(EnumType.STRING)
    @Getter(AccessLevel.NONE)
    @Column(name = "off_hand_kind", length = 16)
    private OffHandKind offHandKind;

    @Getter(AccessLevel.NONE)
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "item_passive", joinColumns = @JoinColumn(name = "item_code"))
    @MapKeyColumn(name = "effect")
    @MapKeyEnumerated(EnumType.STRING)
    @Column(name = "amount")
    private Map<PassiveEffect, Integer> passives = new EnumMap<>(PassiveEffect.class);

    public Item(String code, String name, String description, EquipmentSlot slot, Rarity rarity, StatBonus bonus,
                int sellValue) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.slot = slot;
        this.rarity = rarity;
        Attributes attributes = bonus.attributes();
        CombatBonus combat = bonus.combat();
        this.bonusMaxHp = combat.maxHp();
        this.bonusPhysicalAttack = combat.physicalAttack();
        this.bonusMagicAttack = combat.magicAttack();
        this.bonusPhysicalDefense = combat.physicalDefense();
        this.bonusMagicDefense = combat.magicDefense();
        this.bonusStrength = attributes.strength();
        this.bonusAgility = attributes.agility();
        this.bonusIntelligence = attributes.intelligence();
        this.bonusVitality = attributes.vitality();
        this.bonusLuck = attributes.luck();
        this.sellValue = sellValue;
    }

    public Item(String code, String name, String description, EquipmentSlot slot, Rarity rarity, StatBonus bonus,
                int sellValue, CharacterClass requiredClass) {
        this(code, name, description, slot, rarity, bonus, sellValue);
        this.requiredClass = requiredClass;
    }

    public static Item consumable(String code, String name, Rarity rarity, ItemEffect effect, int effectPower,
                                  int sellValue, int buyPrice) {
        Item item = new Item(code, name, "", null, rarity, StatBonus.NONE, sellValue);
        item.effect = effect;
        item.effectPower = effectPower;
        item.buyPrice = buyPrice;
        return item;
    }

    public StatBonus bonus() {
        return new StatBonus(
                new Attributes(bonusStrength, bonusAgility, bonusIntelligence, bonusVitality, bonusLuck),
                new CombatBonus(bonusMaxHp, bonusPhysicalAttack, bonusMagicAttack, bonusPhysicalDefense,
                        bonusMagicDefense, 0, 0));
    }

    Item twoHanded() {
        if (slot != EquipmentSlot.WEAPON) {
            throw new IllegalStateException(code + " is not a weapon");
        }
        this.twoHanded = true;
        return this;
    }

    Item offHand(OffHandKind kind) {
        if (slot != EquipmentSlot.OFF_HAND) {
            throw new IllegalStateException(code + " is not an off-hand");
        }
        this.offHandKind = kind;
        return this;
    }

    Item withPassive(PassiveEffect effect, int amount) {
        passives.put(effect, new Passive(effect, amount).amount());
        return this;
    }

    public List<Passive> passives() {
        return passives.entrySet().stream()
                .map(entry -> new Passive(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(Passive::effect))
                .toList();
    }

    public Optional<OffHandKind> offHandKind() {
        return Optional.ofNullable(offHandKind);
    }

    public Set<Element> elements() {
        return Arrays.stream(Element.values())
                .filter(element -> passives.containsKey(PassiveEffect.damageOf(element)))
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Element.class)));
    }

    public boolean usableBy(CharacterClass characterClass) {
        return requiredClass == null || requiredClass == characterClass;
    }

    public boolean isEquipment() {
        return slot != null;
    }

    public boolean isConsumable() {
        return effect != null;
    }

    public boolean isMaterial() {
        return slot == null && effect == null && !keyItem;
    }

    public Optional<Integer> buyPrice() {
        return Optional.ofNullable(buyPrice);
    }
}
