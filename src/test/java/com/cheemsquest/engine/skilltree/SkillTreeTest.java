package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatBonus;
import com.cheemsquest.engine.attribute.StatBonus;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Set;

import static com.cheemsquest.engine.skilltree.Talent.BIG_BONKER;
import static com.cheemsquest.engine.skilltree.Talent.BIG_BRAIN;
import static com.cheemsquest.engine.skilltree.Talent.BITE;
import static com.cheemsquest.engine.skilltree.Talent.BONK;
import static com.cheemsquest.engine.skilltree.Talent.BONKING_SPIN;
import static com.cheemsquest.engine.skilltree.Talent.BREAKTHROUGH;
import static com.cheemsquest.engine.skilltree.Talent.BUFF_PAWS;
import static com.cheemsquest.engine.skilltree.Talent.CRITICAL_BORK;
import static com.cheemsquest.engine.skilltree.Talent.DEMOLISHING_STRIKE;
import static com.cheemsquest.engine.skilltree.Talent.EXTRA_CHONK;
import static com.cheemsquest.engine.skilltree.Talent.RAGE;
import static com.cheemsquest.engine.skilltree.Talent.REFLECTING;
import static com.cheemsquest.engine.skilltree.Talent.STONKS;
import static com.cheemsquest.engine.skilltree.Talent.STUNNING_RESPECT;
import static com.cheemsquest.engine.skilltree.Talent.SUCH_WEALTH;
import static com.cheemsquest.engine.skilltree.Talent.THICC_FUR;
import static com.cheemsquest.engine.skilltree.Talent.WEATHERPROOF_FUR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SkillTreeTest {

    private final SkillTree tree = SkillTree.WARRIOR;

    @Nested
    class CheemsLayout {

        @Test
        void containsTheWarriorTalentsWithBonkAsRoot() {
            assertThat(tree.root()).isEqualTo(BONK);
            assertThat(tree.talents()).containsExactlyInAnyOrder(BONK, BUFF_PAWS, EXTRA_CHONK, SUCH_WEALTH, BITE,
                    THICC_FUR, STONKS, CRITICAL_BORK, BIG_BRAIN, BONKING_SPIN, STUNNING_RESPECT, BREAKTHROUGH, RAGE,
                    BIG_BONKER, WEATHERPROOF_FUR, DEMOLISHING_STRIKE, REFLECTING);
        }

        @Test
        void costsSixteenPointsToLearnEverything() {
            assertThat(tree.spentPoints(Set.of(Talent.values()))).isEqualTo(16);
            assertThat(tree.availablePoints(17, Set.of(Talent.values()))).isZero();
        }

        @Test
        void branchesFromBonkIntoThreePaths() {
            assertThat(tree.neighbours(BONK)).containsExactlyInAnyOrder(BUFF_PAWS, EXTRA_CHONK, SUCH_WEALTH);
        }

        @Test
        void bottomSkillsCanBeReachedFromTwoSides() {
            assertThat(tree.neighbours(BONKING_SPIN)).containsExactlyInAnyOrder(CRITICAL_BORK, THICC_FUR, RAGE, BIG_BONKER);
            assertThat(tree.neighbours(STUNNING_RESPECT))
                    .containsExactlyInAnyOrder(THICC_FUR, BIG_BRAIN, RAGE, WEATHERPROOF_FUR);
        }

        @Test
        void gearSkillsSitAtTheBottomBehindRage() {
            assertThat(tree.neighbours(DEMOLISHING_STRIKE)).containsExactlyInAnyOrder(BIG_BONKER, RAGE);
            assertThat(tree.neighbours(REFLECTING)).containsExactlyInAnyOrder(WEATHERPROOF_FUR, RAGE);
            assertThat(tree.neighbours(RAGE)).contains(BREAKTHROUGH);
            assertThat(tree.spot(DEMOLISHING_STRIKE)).contains(new TreeSpot(1, 6));
        }

        @Test
        void linksWorkBothWays() {
            for (Talent talent : tree.talents()) {
                for (Talent neighbour : tree.neighbours(talent)) {
                    assertThat(tree.neighbours(neighbour)).contains(talent);
                }
            }
        }
    }

    @Nested
    class States {

        @Test
        void freshCharacterOwnsOnlyTheRoot() {
            assertThat(tree.state(BONK, Set.of())).isEqualTo(TalentState.LEARNED);
            assertThat(tree.state(BUFF_PAWS, Set.of())).isEqualTo(TalentState.AVAILABLE);
            assertThat(tree.state(EXTRA_CHONK, Set.of())).isEqualTo(TalentState.AVAILABLE);
            assertThat(tree.state(SUCH_WEALTH, Set.of())).isEqualTo(TalentState.AVAILABLE);
            assertThat(tree.state(BITE, Set.of())).isEqualTo(TalentState.LOCKED);
            assertThat(tree.state(BONKING_SPIN, Set.of())).isEqualTo(TalentState.LOCKED);
        }

        @Test
        void learningATalentOpensItsNeighbours() {
            Set<Talent> learned = Set.of(BUFF_PAWS);

            assertThat(tree.state(BUFF_PAWS, learned)).isEqualTo(TalentState.LEARNED);
            assertThat(tree.state(BITE, learned)).isEqualTo(TalentState.AVAILABLE);
            assertThat(tree.state(CRITICAL_BORK, learned)).isEqualTo(TalentState.LOCKED);
        }

        @Test
        void spinOpensThroughEitherPath() {
            assertThat(tree.state(BONKING_SPIN, Set.of(BUFF_PAWS, BITE, CRITICAL_BORK)))
                    .isEqualTo(TalentState.AVAILABLE);
            assertThat(tree.state(BONKING_SPIN, Set.of(EXTRA_CHONK, THICC_FUR)))
                    .isEqualTo(TalentState.AVAILABLE);
        }

        @Test
        void respectOpensThroughEitherPath() {
            assertThat(tree.state(STUNNING_RESPECT, Set.of(EXTRA_CHONK, THICC_FUR)))
                    .isEqualTo(TalentState.AVAILABLE);
            assertThat(tree.state(STUNNING_RESPECT, Set.of(SUCH_WEALTH, STONKS, BIG_BRAIN)))
                    .isEqualTo(TalentState.AVAILABLE);
            assertThat(tree.state(STUNNING_RESPECT, Set.of(SUCH_WEALTH, STONKS)))
                    .isEqualTo(TalentState.LOCKED);
        }

        @Test
        void rejectsTalentOutsideTheTree() {
            SkillTree small = SkillTree.rootedAt(BONK).link(BONK, BITE).build();

            assertThatThrownBy(() -> small.state(STONKS, Set.of())).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> small.neighbours(STONKS)).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class Points {

        @Test
        void eachLevelAfterTheFirstGivesOnePoint() {
            assertThat(tree.availablePoints(1, Set.of())).isZero();
            assertThat(tree.availablePoints(4, Set.of())).isEqualTo(3);
        }

        @Test
        void rootIsFreeAndForeignTalentsAreIgnored() {
            SkillTree small = SkillTree.rootedAt(BONK).link(BONK, BITE).build();

            assertThat(small.spentPoints(Set.of(BONK))).isZero();
            assertThat(small.spentPoints(Set.of(BITE, STONKS))).isEqualTo(1);
        }

        @Test
        void canLearnNeedsAnAvailableTalentAndAFreePoint() {
            assertThat(tree.canLearn(BUFF_PAWS, 2, Set.of())).isTrue();
            assertThat(tree.canLearn(BUFF_PAWS, 1, Set.of())).isFalse();
            assertThat(tree.canLearn(BITE, 5, Set.of())).isFalse();
            assertThat(tree.canLearn(BUFF_PAWS, 5, Set.of(BUFF_PAWS))).isFalse();
            assertThat(tree.canLearn(BITE, 2, Set.of(BUFF_PAWS))).isFalse();
            assertThat(tree.canLearn(BITE, 3, Set.of(BUFF_PAWS))).isTrue();
        }
    }

    @Nested
    class Passives {

        @Test
        void statPassivesAddUp() {
            Set<Talent> learned = Set.of(BUFF_PAWS, EXTRA_CHONK, THICC_FUR, BITE);

            assertThat(tree.statBonus(learned)).isEqualTo(
                    new StatBonus(new Attributes(1, 0, 0, 2, 0), new CombatBonus(0, 0, 0, 2, 2, 0, 0)));
            assertThat(tree.statBonus(Set.of())).isEqualTo(StatBonus.NONE);
        }

        @Test
        void percentPassivesAreReportedPerEffect() {
            Set<Talent> learned = Set.of(SUCH_WEALTH, STONKS, BIG_BRAIN, BUFF_PAWS, BITE, CRITICAL_BORK);

            assertThat(tree.percentBonus(PassiveEffect.GOLD_PERCENT, learned)).isEqualTo(10);
            assertThat(tree.percentBonus(PassiveEffect.EXPERIENCE_PERCENT, learned)).isEqualTo(5);
            assertThat(tree.percentBonus(PassiveEffect.CRIT_PERCENT, learned)).isEqualTo(5);
            assertThat(tree.percentBonus(PassiveEffect.CRIT_PERCENT, Set.of())).isZero();
        }

        @ParameterizedTest
        @EnumSource(value = PassiveEffect.class, names = {"GOLD_PERCENT", "EXPERIENCE_PERCENT"})
        void rewardEffectsGiveNoStats(PassiveEffect effect) {
            assertThat(new Passive(effect, 5).statBonus()).isEqualTo(StatBonus.NONE);
        }

        @Test
        void critPassiveRaisesCritPercent() {
            assertThat(new Passive(PassiveEffect.CRIT_PERCENT, 5).statBonus())
                    .isEqualTo(StatBonus.of(new CombatBonus(0, 0, 0, 0, 0, 0, 5)));
        }

        @Test
        void activeTalentsHaveNoPassive() {
            assertThat(BONK.isActive()).isTrue();
            assertThat(BONK.passive()).isEmpty();
            assertThat(STUNNING_RESPECT.displayName()).isEqualTo("Stunning Respect");
            assertThat(BIG_BRAIN.isActive()).isFalse();
            assertThat(BIG_BRAIN.passive()).contains(new Passive(PassiveEffect.EXPERIENCE_PERCENT, 5));
        }

        @ParameterizedTest
        @CsvSource({"8, 10, 1", "20, 5, 1", "100, 10, 10", "35, 10, 4", "0, 10, 0", "50, 0, 0"})
        void percentBonusRoundsUp(int amount, int percent, int bonus) {
            assertThat(Passive.percentOf(amount, percent)).isEqualTo(bonus);
        }

        @Test
        void percentBonusRejectsNegatives() {
            assertThatThrownBy(() -> Passive.percentOf(-1, 10)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> Passive.percentOf(10, -1)).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void rejectsInvalidPassive() {
            assertThatThrownBy(() -> new Passive(null, 1)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> new Passive(PassiveEffect.STRENGTH, 0)).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class Building {

        @Test
        void rejectsMissingRootOrTalents() {
            assertThatThrownBy(() -> SkillTree.rootedAt(null)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> SkillTree.rootedAt(BONK).link(BONK, null))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> SkillTree.rootedAt(BONK).link(null, BITE))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void rejectsSelfLink() {
            assertThatThrownBy(() -> SkillTree.rootedAt(BONK).link(BITE, BITE))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("itself");
        }

        @Test
        void rejectsTalentsUnreachableFromRoot() {
            assertThatThrownBy(() -> SkillTree.rootedAt(BONK).link(BONK, BITE).link(STONKS, BIG_BRAIN).build())
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("STONKS")
                    .hasMessageContaining("BIG_BRAIN");
        }

        @Test
        void builtTreeIsImmutable() {
            SkillTree.Builder builder = SkillTree.rootedAt(BONK).link(BONK, BITE);
            SkillTree built = builder.build();
            builder.link(BITE, STONKS);

            assertThat(built.talents()).containsExactlyInAnyOrder(BONK, BITE);
            assertThat(built.neighbours(BITE)).containsExactly(BONK);
            assertThatThrownBy(() -> built.talents().clear()).isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void rootAloneIsAValidTree() {
            SkillTree lonely = SkillTree.rootedAt(BONK).build();

            assertThat(lonely.talents()).containsExactly(BONK);
            assertThat(lonely.neighbours(BONK)).isEmpty();
        }
    }
}
