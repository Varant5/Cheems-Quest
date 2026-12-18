package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.ConstantRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.skilltree.SkillTree;
import com.cheemsquest.engine.skilltree.Talent;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SkillRankTest {

    private static int bonk(Map<String, Integer> ranks) {
        Combatant cheems = new Combatant("Cheems", CombatStats.basic(100, 20, 0)).withRanks(ranks);
        Combatant doge = new Combatant("Doge", CombatStats.basic(500, 1, 0));
        return new Bonk().use(cheems, List.of(doge), ConstantRandom.NEUTRAL).hits().getFirst().damage();
    }

    @Test
    void basicAttackRanksAddFivePercentDamage() {
        assertThat(bonk(Map.of())).isEqualTo(20);
        assertThat(bonk(Map.of("BONK", 2))).isEqualTo(21);
        assertThat(bonk(Map.of("BONK", 3))).isEqualTo(22);
    }

    @Test
    void ranksOfOtherSkillsDoNotLeak() {
        assertThat(bonk(Map.of("BITE", 3))).isEqualTo(20);
    }

    @Test
    void upgradesCostPointsFromTheSamePool() {
        SkillTree tree = SkillTree.WARRIOR;
        Set<Talent> learned = EnumSet.of(Talent.BUFF_PAWS);
        Map<Talent, Integer> ranks = new EnumMap<>(Map.of(Talent.BONK, 3));

        assertThat(tree.spentPoints(learned, ranks)).isEqualTo(3);
        assertThat(tree.availablePoints(4, learned, ranks)).isZero();
        assertThat(tree.canLearn(Talent.BITE, 4, learned, ranks)).isFalse();
        assertThat(tree.canLearn(Talent.BITE, 5, learned, ranks)).isTrue();
    }

    @Test
    void onlyLearnedSkillsBelowTheirCapCanBeUpgraded() {
        SkillTree tree = SkillTree.WARRIOR;
        Set<Talent> learned = EnumSet.of(Talent.BUFF_PAWS);

        assertThat(tree.canUpgrade(Talent.BONK, 5, learned, Map.of())).isTrue();
        assertThat(tree.canUpgrade(Talent.BONK, 5, learned, Map.of(Talent.BONK, 3))).isFalse();
        assertThat(tree.canUpgrade(Talent.BITE, 5, learned, Map.of())).isFalse();
        assertThat(tree.canUpgrade(Talent.BUFF_PAWS, 5, learned, Map.of())).isFalse();
        assertThat(tree.canUpgrade(Talent.BONK, 2, learned, Map.of())).isFalse();
    }

    @Test
    void rankIsZeroUntilLearned() {
        SkillTree tree = SkillTree.WARRIOR;

        assertThat(tree.rank(Talent.BONK, Set.of(), Map.of())).isEqualTo(1);
        assertThat(tree.rank(Talent.BITE, Set.of(), Map.of())).isZero();
        assertThat(tree.rank(Talent.BONK, Set.of(), Map.of(Talent.BONK, 2))).isEqualTo(2);
    }

    @Test
    void mageSkillsStopAtRankTwoAndPassivesAtOne() {
        assertThat(Talent.BONK.maxRank()).isEqualTo(3);
        assertThat(Talent.SHANK.maxRank()).isEqualTo(3);
        assertThat(Talent.FIRE_BREATH.maxRank()).isEqualTo(2);
        assertThat(Talent.STAFF_HIT.maxRank()).isEqualTo(2);
        assertThat(Talent.MANA_NAP.maxRank()).isEqualTo(1);
        assertThat(Talent.EXTRA_CHONK.maxRank()).isEqualTo(1);
    }
}
