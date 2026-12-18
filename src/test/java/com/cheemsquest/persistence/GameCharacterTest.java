package com.cheemsquest.persistence;

import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatBonus;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.Resistances;
import com.cheemsquest.engine.attribute.StatBonus;
import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.item.EquipmentSlot;
import com.cheemsquest.engine.item.GearRequirement;
import com.cheemsquest.engine.item.ItemEffect;
import com.cheemsquest.engine.item.Loadout;
import com.cheemsquest.engine.item.OffHandKind;
import com.cheemsquest.engine.item.Rarity;
import com.cheemsquest.engine.skill.SkillType;
import com.cheemsquest.engine.skilltree.Passive;
import com.cheemsquest.engine.skilltree.PassiveEffect;
import com.cheemsquest.engine.skilltree.Talent;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameCharacterTest {

    private static final Item STICK = new Item("VERY_STICK", "Very Stick", "", EquipmentSlot.WEAPON, Rarity.COMMON,
            StatBonus.of(new CombatBonus(0, 2, 0, 0, 0, 0, 0)), 2);
    private static final Item BONK = new Item("LEGENDARY_BONK", "Legendary Bonk", "", EquipmentSlot.WEAPON,
            Rarity.LEGENDARY, StatBonus.of(new CombatBonus(0, 8, 0, 0, 0, 0, 0)), 150);
    private static final Item HELMET = new Item("STONKS_HELMET", "Stonks Helmet", "", EquipmentSlot.HEAD, Rarity.EPIC,
            StatBonus.of(new CombatBonus(10, 0, 0, 3, 0, 0, 0)), 40);
    private static final Item BURGER = Item.consumable("CHEEMSBURGER", "Cheemsburger", Rarity.COMMON, ItemEffect.HEAL,
            30, 5, 15);
    private static final Item COIN = Item.consumable("DOGE_COIN", "Doge Coin", Rarity.LEGENDARY,
            ItemEffect.PERMANENT_MAIN_ATTRIBUTE, 1, 200, 500);
    private static final Item BELT = new Item("POWER_BELT", "Power Belt", "", EquipmentSlot.BODY, Rarity.RARE,
            new StatBonus(new Attributes(2, 0, 0, 1, 0), CombatBonus.NONE), 30);
    private static final CombatStats FRESH = new CombatStats(60, 10, 2, 1, 0, 3, 10);
    private static final Item DICE = Item.consumable("LUCKY_DICE", "Lucky Dice", Rarity.RARE,
            ItemEffect.GUARANTEED_CRIT, 0, 15, 40);

    private final GameCharacter cheems = new GameCharacter(null, "Cheems", CharacterClass.WARRIOR, null);

    @Test
    void experienceBelowThresholdKeepsLevel() {
        int levels = cheems.gainExperience(49);

        assertThat(levels).isZero();
        assertThat(cheems.getLevel()).isEqualTo(1);
        assertThat(cheems.getExperience()).isEqualTo(49);
        assertThat(cheems.experienceForNextLevel()).isEqualTo(50);
    }

    @Test
    void levelUpGrantsAttributePointsAndRestoresHp() {
        cheems.updateHp(10);

        int levels = cheems.gainExperience(50);

        assertThat(levels).isEqualTo(1);
        assertThat(cheems.getLevel()).isEqualTo(2);
        assertThat(cheems.attributePoints()).isEqualTo(2);
        assertThat(cheems.stats()).isEqualTo(FRESH);
        assertThat(cheems.getCurrentHp()).isEqualTo(60);
        assertThat(cheems.experienceForNextLevel()).isEqualTo(150);
    }

    @Test
    void bigRewardCanGrantSeveralLevels() {
        int levels = cheems.gainExperience(300);

        assertThat(levels).isEqualTo(3);
        assertThat(cheems.getLevel()).isEqualTo(4);
        assertThat(cheems.attributePoints()).isEqualTo(6);
    }

    @Test
    void classDecidesTheScaling() {
        GameCharacter wizard = new GameCharacter(null, "Wizard", CharacterClass.MAGE, null);

        assertThat(wizard.mainAttribute()).isEqualTo(Attribute.INTELLIGENCE);
        assertThat(wizard.stats()).isEqualTo(new CombatStats(62, 2, 10, 0, 1, 2, 11));
        assertThat(wizard.getCurrentHp()).isEqualTo(62);
        assertThatThrownBy(() -> new GameCharacter(null, "Nobody", null, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void newItemsAreNotEquipped() {
        cheems.addItem(STICK);

        assertThat(cheems.getInventory()).singleElement().satisfies(slot -> assertThat(slot.isEquipped()).isFalse());
        assertThat(cheems.stats()).isEqualTo(FRESH);
    }

    @Test
    void equippedItemsAddTheirBonuses() {
        cheems.equip(cheems.addItem(STICK));
        cheems.equip(cheems.addItem(HELMET));

        assertThat(cheems.stats()).isEqualTo(new CombatStats(70, 12, 2, 4, 0, 3, 10));
        assertThat(cheems.baseAttributes()).isEqualTo(cheems.profile().startingAttributes());
    }

    @Test
    void gearAttributesFeedTheScaling() {
        cheems.equip(cheems.addItem(BELT));

        assertThat(cheems.attributes()).isEqualTo(new Attributes(7, 3, 1, 6, 2));
        assertThat(cheems.stats()).isEqualTo(new CombatStats(66, 14, 2, 2, 0, 3, 10));
    }

    @Test
    void equippingReplacesItemInTheSameSlot() {
        InventorySlot stick = cheems.addItem(STICK);
        InventorySlot bone = cheems.addItem(BONK);
        cheems.equip(stick);

        cheems.equip(bone);

        assertThat(stick.isEquipped()).isFalse();
        assertThat(bone.isEquipped()).isTrue();
        assertThat(cheems.stats().physicalAttack()).isEqualTo(18);
    }

    private static Item greatBonk() {
        return new Item("GREAT_BONK", "Great Bonk", "", EquipmentSlot.WEAPON, Rarity.EPIC,
                StatBonus.of(new CombatBonus(0, 9, 0, 0, 0, 0, 0)), 80).twoHanded();
    }

    private static Item potLid() {
        return new Item("POT_LID", "Pot Lid", "", EquipmentSlot.OFF_HAND, Rarity.COMMON,
                StatBonus.of(new CombatBonus(0, 0, 0, 2, 1, 0, 0)), 4).offHand(OffHandKind.SHIELD);
    }

    @Test
    void twoHandedWeaponTakesOffTheOffHand() {
        InventorySlot stick = cheems.addItem(STICK);
        InventorySlot lid = cheems.addItem(potLid());
        cheems.equip(stick);
        cheems.equip(lid);
        assertThat(cheems.loadout()).isEqualTo(new Loadout(false, Optional.of(OffHandKind.SHIELD)));

        InventorySlot bonk = cheems.addItem(greatBonk());
        cheems.equip(bonk);

        assertThat(stick.isEquipped()).isFalse();
        assertThat(lid.isEquipped()).isFalse();
        assertThat(cheems.loadout()).isEqualTo(new Loadout(true, Optional.empty()));
        assertThat(cheems.loadout().satisfies(GearRequirement.TWO_HANDED_WEAPON)).isTrue();
    }

    @Test
    void offHandTakesOffTheTwoHandedWeapon() {
        InventorySlot bonk = cheems.addItem(greatBonk());
        InventorySlot helmet = cheems.addItem(HELMET);
        cheems.equip(bonk);
        cheems.equip(helmet);

        InventorySlot lid = cheems.addItem(potLid());
        cheems.equip(lid);

        assertThat(bonk.isEquipped()).isFalse();
        assertThat(helmet.isEquipped()).isTrue();
        assertThat(cheems.loadout().satisfies(GearRequirement.SHIELD)).isTrue();
        assertThat(Loadout.EMPTY).isEqualTo(new GameCharacter(null, "Bare", CharacterClass.ROGUE, null).loadout());
    }

    @Test
    void oneHandedWeaponKeepsTheOffHand() {
        InventorySlot lid = cheems.addItem(potLid());
        cheems.equip(lid);

        cheems.equip(cheems.addItem(STICK));

        assertThat(lid.isEquipped()).isTrue();
        assertThat(cheems.stats().physicalDefense()).isEqualTo(3);
    }

    @Test
    void gearPassivesAddToTalentsResistancesAndCrit() {
        Item raincoat = new Item("SOGGY_RAINCOAT", "Soggy Raincoat", "", EquipmentSlot.BODY, Rarity.COMMON,
                StatBonus.NONE, 1).withPassive(PassiveEffect.WATER_RESIST, 10);
        Item ring = new Item("GREEDY_RING", "Greedy Ring", "", EquipmentSlot.RING, Rarity.RARE, StatBonus.NONE, 1)
                .withPassive(PassiveEffect.GOLD_PERCENT, 5)
                .withPassive(PassiveEffect.CRIT_PERCENT, 4)
                .withPassive(PassiveEffect.PHYSICAL_DAMAGE_PERCENT, 10);
        InventorySlot coat = cheems.addItem(raincoat);
        cheems.equip(coat);
        cheems.equip(cheems.addItem(ring));

        assertThat(cheems.resistances()).isEqualTo(new Resistances(0, 10, 0, 0));
        assertThat(cheems.stats().resistances().water()).isEqualTo(10);
        assertThat(cheems.stats().critPercent()).isEqualTo(14);
        assertThat(cheems.percentBonus(PassiveEffect.GOLD_PERCENT)).isEqualTo(5);
        assertThat(cheems.percentBonus(PassiveEffect.PHYSICAL_DAMAGE_PERCENT)).isEqualTo(10);
        assertThat(ring.passives()).extracting(Passive::effect)
                .containsExactly(PassiveEffect.GOLD_PERCENT, PassiveEffect.CRIT_PERCENT,
                        PassiveEffect.PHYSICAL_DAMAGE_PERCENT);

        cheems.unequip(coat);

        assertThat(cheems.resistances()).isEqualTo(Resistances.NONE);
    }

    @Test
    void gripAndOffHandKindOnlyFitTheirSlots() {
        assertThatThrownBy(HELMET::twoHanded).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> STICK.offHand(OffHandKind.ORB)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> STICK.withPassive(PassiveEffect.LUCK, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThat(STICK.offHandKind()).isEmpty();
        assertThat(STICK.isTwoHanded()).isFalse();
    }

    @Test
    void unequippingHpItemCapsCurrentHp() {
        cheems.equip(cheems.addItem(HELMET));
        cheems.restoreHp();
        assertThat(cheems.getCurrentHp()).isEqualTo(70);

        cheems.unequip(cheems.getInventory().getFirst());

        assertThat(cheems.getCurrentHp()).isEqualTo(60);
    }

    @Test
    void levelUpWithGearHealsToEffectiveMaxHp() {
        cheems.equip(cheems.addItem(HELMET));

        cheems.gainExperience(50);

        assertThat(cheems.getCurrentHp()).isEqualTo(70);
    }

    @Test
    void classItemsOnlyFitTheirClass() {
        Item wand = new Item("STAR_WAND", "Star Wand", "", EquipmentSlot.WEAPON, Rarity.RARE,
                new StatBonus(new Attributes(0, 0, 1, 0, 0), new CombatBonus(0, 0, 4, 0, 0, 0, 0)), 25,
                CharacterClass.MAGE);
        GameCharacter wizard = new GameCharacter(null, "Wizard", CharacterClass.MAGE, null);

        wizard.equip(wizard.addItem(wand));

        assertThat(wizard.stats().magicAttack()).isEqualTo(16);
        assertThat(wand.usableBy(CharacterClass.WARRIOR)).isFalse();
        assertThat(STICK.usableBy(CharacterClass.MAGE)).isTrue();
        InventorySlot foreign = cheems.addItem(wand);
        assertThatThrownBy(() -> cheems.equip(foreign)).isInstanceOf(IllegalArgumentException.class);
        assertThat(foreign.isEquipped()).isFalse();
    }

    @Test
    void cannotEquipSomeoneElsesItem() {
        GameCharacter doge = new GameCharacter(null, "Doge", CharacterClass.WARRIOR, null);
        InventorySlot dogesStick = doge.addItem(STICK);

        assertThatThrownBy(() -> cheems.equip(dogesStick)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sellingRemovesUnequippedCopiesAndPaysGold() {
        InventorySlot worn = cheems.addItem(STICK);
        cheems.equip(worn);
        cheems.addItem(STICK);
        cheems.addItem(STICK);
        cheems.addItem(HELMET);

        int earned = cheems.sell("VERY_STICK", 2);

        assertThat(earned).isEqualTo(4);
        assertThat(cheems.getGold()).isEqualTo(4);
        assertThat(cheems.getInventory()).first().isSameAs(worn);
        assertThat(cheems.getInventory()).extracting(slot -> slot.getItem().getCode())
                .containsExactly("VERY_STICK", "STONKS_HELMET");
        assertThat(cheems.stats().physicalAttack()).isEqualTo(12);
    }

    @Test
    void cannotSellEquippedOrMissingCopies() {
        cheems.equip(cheems.addItem(STICK));
        cheems.addItem(STICK);

        assertThatThrownBy(() -> cheems.sell("VERY_STICK", 2)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> cheems.sell("VERY_STICK", 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> cheems.sell("LEGENDARY_BONK", 1)).isInstanceOf(IllegalArgumentException.class);
        assertThat(cheems.getInventory()).hasSize(2);
        assertThat(cheems.getGold()).isZero();
    }

    @Test
    void buyingPaysGoldAndAddsCopies() {
        cheems.addGold(50);

        int paid = cheems.buy(BURGER, 3);

        assertThat(paid).isEqualTo(45);
        assertThat(cheems.getGold()).isEqualTo(5);
        assertThat(cheems.getInventory()).hasSize(3).allSatisfy(slot -> assertThat(slot.getItem()).isEqualTo(BURGER));
    }

    @Test
    void cannotBuyWithoutGoldOrItemsNotForSale() {
        cheems.addGold(14);

        assertThatThrownBy(() -> cheems.buy(BURGER, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> cheems.buy(STICK, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> cheems.addGold(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThat(cheems.getGold()).isEqualTo(14);
        assertThat(cheems.getInventory()).isEmpty();
    }

    @Test
    void burgerHealsUpToMaxHpAndIsConsumed() {
        cheems.updateHp(45);
        InventorySlot burger = cheems.addItem(BURGER);

        int healed = cheems.use(burger);

        assertThat(healed).isEqualTo(15);
        assertThat(cheems.getCurrentHp()).isEqualTo(60);
        assertThat(cheems.getInventory()).isEmpty();
    }

    @Test
    void dogeCoinRaisesTheMainAttributeForever() {
        cheems.use(cheems.addItem(COIN));

        assertThat(cheems.mainAttribute()).isEqualTo(Attribute.STRENGTH);
        assertThat(cheems.getMainAttributeBonus()).isEqualTo(1);
        assertThat(cheems.baseAttributes().strength()).isEqualTo(6);
        assertThat(cheems.stats().physicalAttack()).isEqualTo(12);
        assertThat(cheems.attributePoints()).isZero();
        assertThat(cheems.getInventory()).isEmpty();
    }

    @Test
    void allocatingSpendsPointsAndHealsByTheVitalityGain() {
        cheems.gainExperience(150);
        cheems.updateHp(30);

        cheems.allocate(new Attributes(1, 0, 0, 2, 0));

        assertThat(cheems.allocatedAttributes()).isEqualTo(new Attributes(1, 0, 0, 2, 0));
        assertThat(cheems.attributePoints()).isEqualTo(1);
        assertThat(cheems.stats().maxHp()).isEqualTo(72);
        assertThat(cheems.getCurrentHp()).isEqualTo(42);
    }

    @Test
    void forgettingAttributesKeepsDogeCoinsAndCapsHp() {
        cheems.gainExperience(50);
        cheems.use(cheems.addItem(COIN));
        cheems.allocate(new Attributes(0, 0, 0, 2, 0));
        assertThat(cheems.getCurrentHp()).isEqualTo(72);

        assertThat(cheems.forgetAttributes()).isEqualTo(2);

        assertThat(cheems.allocatedAttributes()).isEqualTo(Attributes.ZERO);
        assertThat(cheems.baseAttributes().strength()).isEqualTo(6);
        assertThat(cheems.attributePoints()).isEqualTo(2);
        assertThat(cheems.getCurrentHp()).isEqualTo(60);
    }

    @Test
    void cannotAllocateNothingOrTooMuch() {
        cheems.gainExperience(50);

        assertThatThrownBy(() -> cheems.allocate(Attributes.ZERO)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> cheems.allocate(new Attributes(0, 0, 0, 0, 3)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(cheems.attributePoints()).isEqualTo(2);
    }

    @Test
    void consumablesCannotBeWornAndGearCannotBeEaten() {
        InventorySlot burger = cheems.addItem(BURGER);
        InventorySlot dice = cheems.addItem(DICE);
        InventorySlot stick = cheems.addItem(STICK);

        assertThatThrownBy(() -> cheems.equip(burger)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> cheems.use(stick)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> cheems.use(dice)).isInstanceOf(IllegalArgumentException.class);
        assertThat(cheems.getInventory()).hasSize(3);
    }

    @Test
    void freshCharacterKnowsOnlyBonk() {
        assertThat(cheems.learnedTalents()).isEmpty();
        assertThat(cheems.skillPoints()).isZero();
        assertThat(cheems.knows(Talent.BONK)).isTrue();
        assertThat(cheems.knows(SkillType.BONK)).isTrue();
        assertThat(cheems.knows(SkillType.BITE)).isFalse();
        assertThat(cheems.knows(SkillType.TOXIC_DROOL)).isFalse();
    }

    @Test
    void learningSpendsPointsAndAddsPassiveStats() {
        cheems.gainExperience(150);

        cheems.learn(Talent.BUFF_PAWS);
        cheems.learn(Talent.BITE);

        assertThat(cheems.skillPoints()).isZero();
        assertThat(cheems.learnedTalents()).containsExactlyInAnyOrder(Talent.BUFF_PAWS, Talent.BITE);
        assertThat(cheems.knows(SkillType.BITE)).isTrue();
        assertThat(cheems.attributes().strength()).isEqualTo(6);
        assertThat(cheems.baseAttributes().strength()).isEqualTo(5);
        assertThat(cheems.stats()).isEqualTo(new CombatStats(60, 12, 2, 2, 0, 3, 10));
    }

    @Test
    void forgettingTalentsRefundsPointsAndCapsHp() {
        cheems.gainExperience(150);
        cheems.learn(Talent.EXTRA_CHONK);
        cheems.learn(Talent.THICC_FUR);
        cheems.updateHp(70);

        assertThat(cheems.forgetTalents()).isEqualTo(2);

        assertThat(cheems.learnedTalents()).isEmpty();
        assertThat(cheems.skillPoints()).isEqualTo(2);
        assertThat(cheems.getCurrentHp()).isEqualTo(60);
    }

    @Test
    void spendingGoldNeedsEnoughGold() {
        cheems.addGold(30);

        cheems.spendGold(25);

        assertThat(cheems.getGold()).isEqualTo(5);
        assertThatThrownBy(() -> cheems.spendGold(6)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> cheems.spendGold(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void cannotLearnWithoutPointsOrOutOfReach() {
        assertThatThrownBy(() -> cheems.learn(Talent.BUFF_PAWS)).isInstanceOf(IllegalArgumentException.class);

        cheems.gainExperience(50);

        assertThatThrownBy(() -> cheems.learn(Talent.BITE)).isInstanceOf(IllegalArgumentException.class);
        assertThat(cheems.learnedTalents()).isEmpty();
    }
}
