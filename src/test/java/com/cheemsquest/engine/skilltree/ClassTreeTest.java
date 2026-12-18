package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatBonus;
import com.cheemsquest.engine.attribute.StatBonus;
import com.cheemsquest.engine.hero.CharacterClass;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.cheemsquest.engine.skilltree.Talent.BACKSTAB;
import static com.cheemsquest.engine.skilltree.Talent.BIG_BRAIN;
import static com.cheemsquest.engine.skilltree.Talent.BITE;
import static com.cheemsquest.engine.skilltree.Talent.BONK;
import static com.cheemsquest.engine.skilltree.Talent.CHAIN_LIGHTNING;
import static com.cheemsquest.engine.skilltree.Talent.CLAW_SWIPE;
import static com.cheemsquest.engine.skilltree.Talent.COMFY_ROBE;
import static com.cheemsquest.engine.skilltree.Talent.CRITICAL_BORK;
import static com.cheemsquest.engine.skilltree.Talent.DOUBLE_TAP;
import static com.cheemsquest.engine.skilltree.Talent.EARTHQUAKE;
import static com.cheemsquest.engine.skilltree.Talent.EARTH_SPIKE;
import static com.cheemsquest.engine.skilltree.Talent.EXTRA_CHONK;
import static com.cheemsquest.engine.skilltree.Talent.FAST_ATTACK;
import static com.cheemsquest.engine.skilltree.Talent.FIRE_BREATH;
import static com.cheemsquest.engine.skilltree.Talent.FLAME_CIRCLE;
import static com.cheemsquest.engine.skilltree.Talent.FLASH_BANG;
import static com.cheemsquest.engine.skilltree.Talent.FROM_THE_SHADOW;
import static com.cheemsquest.engine.skilltree.Talent.GALAXY_BRAIN;
import static com.cheemsquest.engine.skilltree.Talent.IN_THE_SHADOW;
import static com.cheemsquest.engine.skilltree.Talent.LIGHTNING_SPEED;
import static com.cheemsquest.engine.skilltree.Talent.LUCKY_TAIL;
import static com.cheemsquest.engine.skilltree.Talent.MANA_NAP;
import static com.cheemsquest.engine.skilltree.Talent.PARALYZING_DART;
import static com.cheemsquest.engine.skilltree.Talent.QUICK_PAWS;
import static com.cheemsquest.engine.skilltree.Talent.SAND_STORM;
import static com.cheemsquest.engine.skilltree.Talent.SHANK;
import static com.cheemsquest.engine.skilltree.Talent.SHARP_CLAWS;
import static com.cheemsquest.engine.skilltree.Talent.SNEAKY_STAB;
import static com.cheemsquest.engine.skilltree.Talent.STAFF_HIT;
import static com.cheemsquest.engine.skilltree.Talent.STEAL;
import static com.cheemsquest.engine.skilltree.Talent.STORM;
import static com.cheemsquest.engine.skilltree.Talent.SUCH_WEALTH;
import static com.cheemsquest.engine.skilltree.Talent.THUNDER_STRIKE;
import static com.cheemsquest.engine.skilltree.Talent.TOXIC_FLASK;
import static com.cheemsquest.engine.skilltree.Talent.WATER_SPLASH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClassTreeTest {

    @ParameterizedTest
    @EnumSource(CharacterClass.class)
    void everyClassTreeHasPlacedTalentsOnDistinctSpots(CharacterClass characterClass) {
        SkillTree tree = characterClass.skillTree();

        assertThat(tree.talents()).hasSize(switch (characterClass) {
            case WARRIOR -> 17;
            case MAGE -> 18;
            case ROGUE -> 18;
        });
        List<TreeSpot> spots = tree.talents().stream().map(talent -> tree.spot(talent).orElseThrow()).toList();
        assertThat(spots).doesNotHaveDuplicates();
        assertThat(tree.spot(tree.root())).contains(new TreeSpot(2, 0));
        assertThat(tree.talents()).contains(EXTRA_CHONK, SUCH_WEALTH, CRITICAL_BORK);
    }

    @Test
    void eachClassHasItsOwnRootAndSkills() {
        assertThat(CharacterClass.WARRIOR.skillTree().root()).isEqualTo(BONK);
        assertThat(CharacterClass.MAGE.skillTree().root()).isEqualTo(STAFF_HIT);
        assertThat(CharacterClass.ROGUE.skillTree().root()).isEqualTo(CLAW_SWIPE);
        assertThat(actives(SkillTree.MAGE)).containsExactly(STAFF_HIT, FIRE_BREATH, FLAME_CIRCLE, WATER_SPLASH, STORM,
                EARTH_SPIKE, SAND_STORM, EARTHQUAKE, THUNDER_STRIKE, CHAIN_LIGHTNING, LIGHTNING_SPEED, MANA_NAP);
        assertThat(actives(SkillTree.ROGUE)).containsExactly(CLAW_SWIPE, DOUBLE_TAP, FAST_ATTACK, IN_THE_SHADOW,
                BACKSTAB, TOXIC_FLASK, SHANK, STEAL, PARALYZING_DART, FLASH_BANG, SNEAKY_STAB, FROM_THE_SHADOW);
    }

    @Test
    void everyActiveTalentBelongsToExactlyOneClass() {
        for (Talent talent : Talent.values()) {
            long owners = Arrays.stream(CharacterClass.values())
                    .filter(characterClass -> characterClass.skillTree().contains(talent))
                    .count();
            if (talent.isActive()) {
                assertThat(owners).as(talent.name()).isEqualTo(1);
            } else {
                assertThat(owners).as(talent.name()).isPositive();
            }
        }
    }

    @Test
    void mageBranchesIntoTheFourElements() {
        SkillTree mage = SkillTree.MAGE;

        assertThat(mage.neighbours(GALAXY_BRAIN)).containsExactlyInAnyOrder(STAFF_HIT, FIRE_BREATH, WATER_SPLASH);
        assertThat(mage.neighbours(SUCH_WEALTH)).containsExactlyInAnyOrder(STAFF_HIT, EARTH_SPIKE, THUNDER_STRIKE);
        assertThat(mage.state(WATER_SPLASH, Set.of(EXTRA_CHONK, COMFY_ROBE))).isEqualTo(TalentState.AVAILABLE);
        assertThat(mage.state(EARTHQUAKE, Set.of(SUCH_WEALTH, EARTH_SPIKE, SAND_STORM)))
                .isEqualTo(TalentState.AVAILABLE);
        assertThat(mage.neighbours(LIGHTNING_SPEED)).containsExactly(CHAIN_LIGHTNING);
        assertThat(mage.neighbours(CRITICAL_BORK)).containsExactlyInAnyOrder(FLAME_CIRCLE, STORM);
        assertThat(mage.neighbours(BIG_BRAIN)).containsExactly(MANA_NAP);
        assertThat(mage.spot(EARTHQUAKE)).contains(new TreeSpot(3, 4));
        assertThatThrownBy(() -> mage.state(BITE, Set.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rogueBranchesIntoSpeedShadowAndTricks() {
        SkillTree rogue = SkillTree.ROGUE;

        assertThat(rogue.neighbours(CLAW_SWIPE)).containsExactlyInAnyOrder(QUICK_PAWS, EXTRA_CHONK, SUCH_WEALTH);
        assertThat(rogue.state(DOUBLE_TAP, Set.of(QUICK_PAWS))).isEqualTo(TalentState.AVAILABLE);
        assertThat(rogue.state(IN_THE_SHADOW, Set.of(EXTRA_CHONK))).isEqualTo(TalentState.AVAILABLE);
        assertThat(rogue.state(TOXIC_FLASK, Set.of(SUCH_WEALTH))).isEqualTo(TalentState.AVAILABLE);
        assertThat(rogue.neighbours(SNEAKY_STAB)).containsExactlyInAnyOrder(IN_THE_SHADOW, FAST_ATTACK, SHANK,
                BACKSTAB);
        assertThat(rogue.neighbours(SHARP_CLAWS)).containsExactly(CRITICAL_BORK);
        assertThat(rogue.spot(LUCKY_TAIL)).contains(new TreeSpot(4, 5));
    }

    @Test
    void fromTheShadowWaitsAtTheBottomBehindDartOrFlashBang() {
        SkillTree rogue = SkillTree.ROGUE;

        assertThat(rogue.neighbours(FROM_THE_SHADOW)).containsExactlyInAnyOrder(PARALYZING_DART, FLASH_BANG);
        assertThat(rogue.neighbours(PARALYZING_DART)).containsExactlyInAnyOrder(CRITICAL_BORK, BACKSTAB,
                FROM_THE_SHADOW);
        assertThat(rogue.neighbours(FLASH_BANG)).containsExactlyInAnyOrder(BACKSTAB, STEAL, FROM_THE_SHADOW);
        assertThat(rogue.state(STEAL, Set.of(SUCH_WEALTH, TOXIC_FLASK, SHANK))).isEqualTo(TalentState.AVAILABLE);
        assertThat(rogue.spot(FROM_THE_SHADOW)).contains(new TreeSpot(2, 6));
        assertThat(rogue.contains(BIG_BRAIN)).isFalse();
    }

    @Test
    void newPassivesRaiseAttributesAndMagicDefense() {
        assertThat(GALAXY_BRAIN.passive().orElseThrow().statBonus())
                .isEqualTo(new StatBonus(Attributes.ZERO.plus(Attribute.INTELLIGENCE, 1), CombatBonus.NONE));
        assertThat(QUICK_PAWS.passive().orElseThrow().statBonus())
                .isEqualTo(new StatBonus(Attributes.ZERO.plus(Attribute.AGILITY, 1), CombatBonus.NONE));
        assertThat(LUCKY_TAIL.passive().orElseThrow().statBonus())
                .isEqualTo(new StatBonus(Attributes.ZERO.plus(Attribute.LUCK, 3), CombatBonus.NONE));
        assertThat(COMFY_ROBE.passive().orElseThrow().statBonus())
                .isEqualTo(StatBonus.of(new CombatBonus(0, 0, 0, 0, 2, 0, 0)));
    }

    @Test
    void activeTalentsDescribeThemselves() {
        assertThat(BACKSTAB.hint()).contains("hurts the weakened");
        assertThat(MANA_NAP.detail()).contains("Heals 25% of max HP and restores 40% mana, then too drowsy to nap next turn");
        assertThat(GALAXY_BRAIN.hint()).isEmpty();
    }

    @Test
    void placementNeedsFreeSpotsAndLinkedTalents() {
        assertThatThrownBy(() -> SkillTree.rootedAt(BONK).link(BONK, BITE).place(BONK, 0, 0).place(BITE, 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SkillTree.rootedAt(BONK).place(BITE, 1, 1).build())
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SkillTree.rootedAt(BONK).place(null, 1, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TreeSpot(-1, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThat(SkillTree.rootedAt(BONK).place(BONK, 0, 0).place(BONK, 0, 0).build().spot(BONK))
                .contains(new TreeSpot(0, 0));
        assertThat(SkillTree.rootedAt(BONK).build().spot(BONK)).isEmpty();
    }

    private static List<Talent> actives(SkillTree tree) {
        return tree.talents().stream().filter(Talent::isActive).collect(Collectors.toList());
    }
}
