package com.cheemsquest.engine.attribute;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScalingProfileTest {

    private static final ScalingProfile PROFILE = new ScalingProfile(
            Attribute.STRENGTH, new Attributes(1, 1, 1, 1, 1), 30, 6, 2, 1, 3);

    @Test
    void warriorStartsAsSturdyBonker() {
        ScalingProfile warrior = ScalingProfile.WARRIOR;

        CombatStats stats = warrior.combatStats(warrior.startingAttributes(), CombatBonus.NONE);

        assertThat(warrior.mainAttribute()).isEqualTo(Attribute.STRENGTH);
        assertThat(stats).isEqualTo(new CombatStats(60, 10, 2, 1, 0, 3, 10));
    }

    @Test
    void derivesCombatStatsFromAttributes() {
        CombatStats stats = PROFILE.combatStats(new Attributes(7, 4, 5, 3, 2), CombatBonus.NONE);

        assertThat(stats.maxHp()).isEqualTo(30 + 6 * 3);
        assertThat(stats.physicalAttack()).isEqualTo(2 * 7 + 4);
        assertThat(stats.magicAttack()).isEqualTo(3 * 5);
        assertThat(stats.physicalDefense()).isEqualTo(2);
        assertThat(stats.magicDefense()).isEqualTo(1);
        assertThat(stats.dodgePercent()).isEqualTo(4);
        assertThat(stats.critPercent()).isEqualTo(ScalingProfile.BASE_CRIT + 2);
    }

    @Test
    void addsGearOnTopOfAttributes() {
        CombatBonus gear = new CombatBonus(10, 3, 2, 4, 5, 1, 2);

        CombatStats stats = PROFILE.combatStats(Attributes.ZERO, gear);

        assertThat(stats).isEqualTo(new CombatStats(40, 3, 2, 4, 5, 1, ScalingProfile.BASE_CRIT + 2));
    }

    @Test
    void capsDodgeAndCrit() {
        Attributes lucky = new Attributes(0, 40, 0, 0, 60);

        CombatStats stats = PROFILE.combatStats(lucky, new CombatBonus(0, 0, 0, 0, 0, 10, 10));

        assertThat(stats.dodgePercent()).isEqualTo(ScalingProfile.DODGE_CAP);
        assertThat(stats.critPercent()).isEqualTo(ScalingProfile.CRIT_CAP);
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "1, 0", "2, 1", "5, 2", "20, 10"})
    void luckGivesSmallRewardBoost(int luck, int percent) {
        assertThat(ScalingProfile.luckRewardPercent(luck)).isEqualTo(percent);
    }

    @Test
    void rejectsNegativeLuck() {
        assertThatThrownBy(() -> ScalingProfile.luckRewardPercent(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsInvalidProfiles() {
        Attributes start = Attributes.ZERO;
        assertThatThrownBy(() -> new ScalingProfile(null, start, 30, 6, 2, 0, 2))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ScalingProfile(Attribute.STRENGTH, null, 30, 6, 2, 0, 2))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ScalingProfile(Attribute.STRENGTH, start, 0, 6, 2, 0, 2))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ScalingProfile(Attribute.STRENGTH, start, 30, -1, 2, 0, 2))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "0, 1, 1, 1, 1, 0, 0",
            "1, -1, 0, 0, 0, 0, 0",
            "1, 0, 0, 0, -1, 0, 0",
            "1, 0, 0, 0, 0, 101, 0",
            "1, 0, 0, 0, 0, 0, -1"})
    void combatStatsRejectInvalidValues(int maxHp, int physical, int magic, int physicalDefense,
                                        int magicDefense, int dodge, int crit) {
        assertThatThrownBy(() -> new CombatStats(maxHp, physical, magic, physicalDefense, magicDefense, dodge, crit))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void combatStatsAddBonuses() {
        CombatStats stats = new CombatStats(50, 10, 2, 1, 0, 3, 10);
        CombatBonus bonus = new CombatBonus(5, 1, 1, 1, 1, 1, 1).plus(CombatBonus.NONE);

        assertThat(stats.plus(bonus)).isEqualTo(new CombatStats(55, 11, 3, 2, 1, 4, 11));
    }
}
