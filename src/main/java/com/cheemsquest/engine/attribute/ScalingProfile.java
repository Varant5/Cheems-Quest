package com.cheemsquest.engine.attribute;

public record ScalingProfile(
        Attribute mainAttribute,
        Attributes startingAttributes,
        int baseHp,
        int hpPerVitality,
        int physicalPerStrength,
        int physicalPerAgility,
        int magicPerIntelligence) {

    public static final int DEFENSE_DIVISOR = 3;
    public static final int DODGE_CAP = 30;
    public static final int BASE_CRIT = 8;
    public static final int CRIT_CAP = 50;
    public static final int LUCK_PER_REWARD_PERCENT = 2;

    public static final ScalingProfile WARRIOR = new ScalingProfile(
            Attribute.STRENGTH,
            new Attributes(5, 3, 1, 5, 2),
            30, 6, 2, 0, 2);

    public static final ScalingProfile MAGE = new ScalingProfile(
            Attribute.INTELLIGENCE,
            new Attributes(1, 2, 5, 5, 3),
            32, 6, 2, 0, 2);

    public static final ScalingProfile ROGUE = new ScalingProfile(
            Attribute.AGILITY,
            new Attributes(2, 4, 1, 5, 4),
            28, 6, 1, 2, 2);

    public ScalingProfile {
        if (mainAttribute == null || startingAttributes == null) {
            throw new IllegalArgumentException("mainAttribute and startingAttributes are required");
        }
        if (baseHp <= 0) {
            throw new IllegalArgumentException("baseHp must be positive, got " + baseHp);
        }
        if (hpPerVitality < 0 || physicalPerStrength < 0 || physicalPerAgility < 0 || magicPerIntelligence < 0) {
            throw new IllegalArgumentException("scaling coefficients cannot be negative");
        }
    }

    public CombatStats combatStats(Attributes attributes, CombatBonus gear) {
        return new CombatStats(
                baseHp + hpPerVitality * attributes.vitality() + gear.maxHp(),
                physicalPerStrength * attributes.strength() + physicalPerAgility * attributes.agility()
                        + gear.physicalAttack(),
                magicPerIntelligence * attributes.intelligence() + gear.magicAttack(),
                attributes.strength() / DEFENSE_DIVISOR + gear.physicalDefense(),
                attributes.intelligence() / DEFENSE_DIVISOR + gear.magicDefense(),
                Math.min(DODGE_CAP, attributes.agility() + gear.dodgePercent()),
                Math.min(CRIT_CAP, BASE_CRIT + attributes.luck() + gear.critPercent()));
    }

    public static int luckRewardPercent(int luck) {
        if (luck < 0) {
            throw new IllegalArgumentException("luck cannot be negative, got " + luck);
        }
        return luck / LUCK_PER_REWARD_PERCENT;
    }
}
