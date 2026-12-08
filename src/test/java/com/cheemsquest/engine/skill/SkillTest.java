package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.model.Combatant;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SkillTest {

    private static final double NEUTRAL_ROLL = 0.5;

    private final Combatant cheems = new Combatant("Cheems", CombatStats.basic(50, 20, 2));

    private static Combatant sharpCheems(int critPercent) {
        return new Combatant("Cheems", new CombatStats(50, 20, 20, 2, 2, 0, critPercent));
    }

    private static Combatant enemy(int defense) {
        return new Combatant("Karen Doge", CombatStats.basic(100, 10, defense));
    }

    @Nested
    class BonkTest {

        private final Skill bonk = new Bonk();

        @Test
        void dealsAttackMinusDefense() {
            Combatant karen = enemy(4);

            SkillResult result = bonk.use(cheems, List.of(karen), FixedRandom.of(NEUTRAL_ROLL));

            assertThat(result.hits()).singleElement().satisfies(hit -> {
                assertThat(hit.damage()).isEqualTo(16);
                assertThat(hit.outcome()).isEqualTo(HitOutcome.HIT);
            });
            assertThat(karen.getHp()).isEqualTo(84);
        }

        @Test
        void criticalHitMultipliesDamage() {
            Combatant karen = enemy(4);

            SkillResult result = bonk.use(sharpCheems(10), List.of(karen), FixedRandom.of(0.05, NEUTRAL_ROLL));

            assertThat(result.hits().getFirst().damage()).isEqualTo(26);
            assertThat(result.hits().getFirst().outcome()).isEqualTo(HitOutcome.CRITICAL);
        }

        @Test
        void critChanceComesFromCritPercent() {
            SkillResult plain = bonk.use(sharpCheems(10), List.of(enemy(4)), FixedRandom.of(0.12, NEUTRAL_ROLL));
            SkillResult sharp = bonk.use(sharpCheems(15), List.of(enemy(4)), FixedRandom.of(0.12, NEUTRAL_ROLL));

            assertThat(plain.hits().getFirst().outcome()).isEqualTo(HitOutcome.HIT);
            assertThat(sharp.hits().getFirst().outcome()).isEqualTo(HitOutcome.CRITICAL);
        }

        @Test
        void luckySkipsTheCritRollAndAlwaysCrits() {
            Combatant karen = enemy(4);
            cheems.bless();

            SkillResult result = bonk.use(cheems, List.of(karen), FixedRandom.of(NEUTRAL_ROLL));

            assertThat(result.hits().getFirst().damage()).isEqualTo(26);
            assertThat(result.hits().getFirst().outcome()).isEqualTo(HitOutcome.CRITICAL);
            assertThat(cheems.isLucky()).isFalse();
        }

        @Test
        void alwaysDealsAtLeastOneDamage() {
            Combatant weakling = new Combatant("Baby Cheems", CombatStats.basic(10, 1, 0));
            Combatant tank = enemy(50);

            SkillResult result = bonk.use(weakling, List.of(tank), FixedRandom.of(NEUTRAL_ROLL));

            assertThat(result.totalDamage()).isEqualTo(1);
        }

        @Test
        void reportsOnlyDamageActuallyDealt() {
            Combatant almostDead = new Combatant("Karen Doge", CombatStats.basic(100, 10, 0), 5);

            SkillResult result = bonk.use(cheems, List.of(almostDead), FixedRandom.of(NEUTRAL_ROLL));

            assertThat(result.totalDamage()).isEqualTo(5);
            assertThat(almostDead.isAlive()).isFalse();
        }

        @Test
        void rejectsMultipleTargets() {
            assertThatThrownBy(() -> bonk.use(cheems, List.of(enemy(0), enemy(0)), FixedRandom.of()))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class BiteTest {

        private final Skill bite = new Bite();

        @Test
        void hitsHard() {
            Combatant karen = enemy(4);

            SkillResult result = bite.use(cheems, List.of(karen), FixedRandom.of(0.9, NEUTRAL_ROLL));

            assertThat(result.totalDamage()).isEqualTo(28);
            assertThat(result.hits().getFirst().outcome()).isEqualTo(HitOutcome.HIT);
        }

        @Test
        void canMiss() {
            Combatant karen = enemy(4);

            SkillResult result = bite.use(cheems, List.of(karen), FixedRandom.of(0.1));

            assertThat(result.hits().getFirst().outcome()).isEqualTo(HitOutcome.MISS);
            assertThat(result.totalDamage()).isZero();
            assertThat(karen.getHp()).isEqualTo(100);
        }

        @Test
        void luckyBiteCannotMissAndCrits() {
            Combatant karen = enemy(4);
            cheems.bless();

            SkillResult result = bite.use(cheems, List.of(karen), FixedRandom.of(NEUTRAL_ROLL));

            assertThat(result.totalDamage()).isEqualTo(44);
            assertThat(result.hits().getFirst().outcome()).isEqualTo(HitOutcome.CRITICAL);
            assertThat(cheems.isLucky()).isFalse();
        }
    }

    @Nested
    class BonkingSpinTest {

        private final Skill spin = new BonkingSpin();

        @Test
        void hitsEveryLivingEnemy() {
            Combatant armored = enemy(4);
            Combatant naked = enemy(0);
            Combatant dead = new Combatant("Dead Doge", CombatStats.basic(10, 1, 0), 0);

            SkillResult result = spin.use(cheems, List.of(armored, dead, naked),
                    FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

            assertThat(result.hits()).extracting(Hit::target, Hit::damage)
                    .containsExactly(
                            org.assertj.core.groups.Tuple.tuple(armored, 10),
                            org.assertj.core.groups.Tuple.tuple(naked, 12));
            assertThat(result.totalDamage()).isEqualTo(22);
        }

        @Test
        void luckySpinCritsEveryone() {
            Combatant armored = enemy(4);
            Combatant naked = enemy(0);
            cheems.bless();

            SkillResult result = spin.use(cheems, List.of(armored, naked), FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

            assertThat(result.hits()).extracting(Hit::damage, Hit::outcome)
                    .containsExactly(
                            org.assertj.core.groups.Tuple.tuple(16, HitOutcome.CRITICAL),
                            org.assertj.core.groups.Tuple.tuple(18, HitOutcome.CRITICAL));
            assertThat(cheems.isLucky()).isFalse();
        }

        @Test
        void rejectsEmptyTargets() {
            assertThatThrownBy(() -> spin.use(cheems, List.of(), FixedRandom.of()))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
