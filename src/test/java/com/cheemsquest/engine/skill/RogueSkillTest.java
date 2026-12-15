package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RogueSkillTest {

    private static final double NEUTRAL_ROLL = 0.5;

    private final Combatant rogue = new Combatant("Sneaky", new CombatStats(54, 20, 2, 1, 0, 0, 0));

    private static Combatant karen() {
        return new Combatant("Karen Doge", new CombatStats(100, 10, 10, 2, 2, 0, 0));
    }

    @ParameterizedTest
    @EnumSource(value = SkillType.class,
            names = {"SNEAKY_NIBBLE", "DOUBLE_NIBBLE", "POISON_PAW", "BACKSTAB", "SMOKE_BORK", "SHANK", "YOINK"})
    void rogueSkillsArePhysical(SkillType type) {
        assertThat(type.skill().damageType()).isEqualTo(DamageType.PHYSICAL);
    }

    @Test
    void sneakyNibbleCritsMoreOftenThanBonk() {
        Combatant sharp = new Combatant("Sneaky", new CombatStats(54, 20, 2, 1, 0, 0, 10));

        Hit bonk = new Bonk().use(sharp, List.of(karen()), FixedRandom.of(0.2, NEUTRAL_ROLL)).hits().getFirst();
        Hit nibble = new SneakyNibble().use(sharp, List.of(karen()), FixedRandom.of(0.2, NEUTRAL_ROLL))
                .hits().getFirst();

        assertThat(bonk.outcome()).isEqualTo(HitOutcome.HIT);
        assertThat(nibble.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(nibble.damage()).isEqualTo(28);
    }

    @Test
    void doubleNibbleBitesTwice() {
        Combatant target = karen();

        SkillResult result = new DoubleNibble().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

        assertThat(result.hits()).extracting(Hit::damage).containsExactly(11, 11);
        assertThat(result.totalDamage()).isEqualTo(22);
        assertThat(target.getHp()).isEqualTo(78);
    }

    @Test
    void eachNibbleRollsItsOwnDodge() {
        Combatant slippery = new Combatant("Cave Bat", new CombatStats(100, 10, 10, 2, 2, 50, 0));

        SkillResult result = new DoubleNibble().use(rogue, List.of(slippery), FixedRandom.of(0.4, 0.6, NEUTRAL_ROLL));

        assertThat(result.hits()).extracting(Hit::outcome).containsExactly(HitOutcome.MISS, HitOutcome.HIT);
        assertThat(slippery.getHp()).isEqualTo(89);
    }

    @Test
    void doubleNibbleStopsWhenTheTargetIsDown() {
        Combatant weak = new Combatant("Lil Doge", new CombatStats(100, 6, 6, 0, 0, 0, 0), 5);

        SkillResult result = new DoubleNibble().use(rogue, List.of(weak), FixedRandom.of(NEUTRAL_ROLL));

        assertThat(result.hits()).hasSize(1);
        assertThat(weak.isAlive()).isFalse();
    }

    @Test
    void poisonPawScratchesAndPoisons() {
        Combatant target = karen();

        Hit hit = new PoisonPaw().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.damage()).isEqualTo(8);
        assertThat(hit.inflicted()).isEqualTo(StatusEffect.poison(3, 5));
        assertThat(target.getStatuses()).containsExactly(StatusEffect.poison(3, 5));
        assertThat(new PoisonPaw().inflicts()).contains(StatusType.POISON);
    }

    @Test
    void backstabHitsWeakenedTargetsMuchHarder() {
        Combatant fresh = karen();
        Combatant poisoned = karen();
        poisoned.afflict(StatusEffect.poison(2, 3));
        Combatant stunned = karen();
        stunned.afflict(StatusEffect.stun(1));
        Combatant bleeding = karen();
        bleeding.afflict(StatusEffect.bleed(2, 4));

        int normal = new Backstab().use(rogue, List.of(fresh), FixedRandom.of(NEUTRAL_ROLL)).totalDamage();
        int sneaky = new Backstab().use(rogue, List.of(poisoned), FixedRandom.of(NEUTRAL_ROLL)).totalDamage();
        int dizzy = new Backstab().use(rogue, List.of(stunned), FixedRandom.of(NEUTRAL_ROLL)).totalDamage();
        int cut = new Backstab().use(rogue, List.of(bleeding), FixedRandom.of(NEUTRAL_ROLL)).totalDamage();

        assertThat(normal).isEqualTo(18);
        assertThat(sneaky).isEqualTo(32);
        assertThat(dizzy).isEqualTo(32);
        assertThat(cut).isEqualTo(32);
    }

    @Test
    void smokeBorkStunsSomeOfTheCrowd() {
        Combatant first = karen();
        Combatant second = karen();

        SkillResult result = new SmokeBork().use(rogue, List.of(first, second),
                FixedRandom.of(NEUTRAL_ROLL, 0.2, NEUTRAL_ROLL, 0.5));

        assertThat(result.hits()).extracting(Hit::damage).containsExactly(9, 9);
        assertThat(first.has(StatusType.STUN)).isTrue();
        assertThat(second.getStatuses()).isEmpty();
        assertThat(new SmokeBork().targeting()).isEqualTo(Targeting.ALL_ENEMIES);
        assertThat(new SmokeBork().inflicts()).contains(StatusType.STUN);
    }

    @Test
    void shankBleedsAndStacksUpToThreeTimes() {
        Combatant target = karen();

        Hit first = new Shank().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();
        new Shank().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL));
        new Shank().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL));
        Hit fourth = new Shank().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(first.damage()).isEqualTo(12);
        assertThat(first.inflicted()).isEqualTo(StatusEffect.bleed(3, 5));
        assertThat(fourth.inflicted()).isEqualTo(StatusEffect.bleed(3, 15));
        assertThat(new Shank().inflicts()).contains(StatusType.BLEED);
    }

    @Test
    void yoinkRobsEachEnemyOnlyOnce() {
        Combatant target = karen();

        Hit first = new Yoink().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();
        Hit second = new Yoink().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(first.damage()).isEqualTo(14);
        assertThat(first.inflicted()).isEqualTo(StatusEffect.robbed());
        assertThat(second.damage()).isEqualTo(14);
        assertThat(second.inflicted()).isNull();
        assertThat(target.getStatuses()).containsExactly(StatusEffect.robbed());
    }

    @Test
    void yoinkThatMissesStealsNothing() {
        Combatant slippery = new Combatant("Cave Bat", new CombatStats(100, 10, 10, 2, 2, 50, 0));

        Hit hit = new Yoink().use(rogue, List.of(slippery), FixedRandom.of(0.4)).hits().getFirst();

        assertThat(hit.outcome()).isEqualTo(HitOutcome.MISS);
        assertThat(hit.inflicted()).isNull();
        assertThat(slippery.has(StatusType.ROBBED)).isFalse();
    }
}
