package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.ConstantRandom;
import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.combat.Battle;
import com.cheemsquest.engine.item.GearRequirement;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RogueSkillTest {

    private static final double NEUTRAL_ROLL = 0.5;

    private final Combatant rogue = new Combatant("Sneaky", new CombatStats(54, 20, 2, 1, 0, 0, 0));

    private static Combatant karen() {
        return new Combatant("Karen Doge", new CombatStats(100, 10, 10, 2, 2, 0, 0));
    }

    private static Combatant slippery() {
        return new Combatant("Cave Bat", new CombatStats(100, 10, 10, 2, 2, 50, 0));
    }

    @ParameterizedTest
    @EnumSource(value = SkillType.class,
            names = {"CLAW_SWIPE", "DOUBLE_TAP", "FAST_ATTACK", "BACKSTAB", "TOXIC_FLASK", "SHANK", "STEAL",
                    "PARALYZING_DART", "FLASH_BANG", "SNEAKY_STAB", "FROM_THE_SHADOW"})
    void rogueSkillsArePhysical(SkillType type) {
        assertThat(type.skill().damageType()).isEqualTo(DamageType.PHYSICAL);
    }

    @Test
    void clawSwipeSometimesDrawsBlood() {
        Combatant cut = karen();
        Combatant lucky = karen();

        Hit bleeding = new ClawSwipe().use(rogue, List.of(cut), FixedRandom.of(NEUTRAL_ROLL, 0.1)).hits().getFirst();
        Hit clean = new ClawSwipe().use(rogue, List.of(lucky), FixedRandom.of(NEUTRAL_ROLL, 0.9)).hits().getFirst();

        assertThat(bleeding.damage()).isEqualTo(18);
        assertThat(bleeding.inflicted()).isEqualTo(StatusEffect.bleed(2, 2));
        assertThat(clean.inflicted()).isNull();
        assertThat(lucky.has(StatusType.BLEED)).isFalse();
        assertThat(new ClawSwipe().cost()).isZero();
    }

    @Test
    void doubleTapStabsTwiceWithTheOffHandBlade() {
        Combatant target = karen();

        SkillResult result = new DoubleTap().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

        assertThat(result.hits()).extracting(Hit::damage).containsExactly(13, 13);
        assertThat(target.getHp()).isEqualTo(74);
        assertThat(new DoubleTap().requires()).contains(GearRequirement.OFF_HAND_BLADE);
    }

    @Test
    void eachTapRollsItsOwnDodgeAndStopsOnAKill() {
        Combatant bat = slippery();
        Combatant weak = new Combatant("Lil Doge", new CombatStats(100, 6, 6, 0, 0, 0, 0), 5);

        SkillResult dodged = new DoubleTap().use(rogue, List.of(bat), FixedRandom.of(0.4, 0.6, NEUTRAL_ROLL));
        SkillResult kill = new DoubleTap().use(rogue, List.of(weak), FixedRandom.of(NEUTRAL_ROLL));

        assertThat(dodged.hits()).extracting(Hit::outcome).containsExactly(HitOutcome.MISS, HitOutcome.HIT);
        assertThat(bat.getHp()).isEqualTo(87);
        assertThat(kill.hits()).hasSize(1);
    }

    @Test
    void fastAttackHastesTheRogue() {
        FastAttack fast = new FastAttack();
        assertThat(fast.usefulFor(rogue)).isTrue();

        SkillResult result = fast.use(rogue, List.of(karen()), FixedRandom.of(NEUTRAL_ROLL));

        assertThat(result.hits().getFirst().damage()).isEqualTo(12);
        assertThat(result.hits().getLast().inflicted()).isEqualTo(StatusEffect.haste(1));
        assertThat(rogue.has(StatusType.HASTE)).isTrue();
        assertThat(fast.usefulFor(rogue)).isFalse();
    }

    @Test
    void inTheShadowHidesTheRogue() {
        InTheShadow shadow = new InTheShadow();

        Hit hide = shadow.use(rogue, List.of(rogue), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hide.inflicted()).isEqualTo(StatusEffect.hidden(2, 30));
        assertThat(rogue.power(StatusType.HIDDEN)).isEqualTo(30);
        assertThat(shadow.usefulFor(rogue)).isFalse();
        assertThat(shadow.targeting()).isEqualTo(Targeting.SELF);
    }

    @Test
    void backstabGrowsWithEveryDebuffUpToThree() {
        Combatant fresh = karen();
        Combatant poisoned = karen();
        poisoned.afflict(StatusEffect.poison(2, 3));
        Combatant suffering = karen();
        suffering.afflict(StatusEffect.poison(2, 3));
        suffering.afflict(StatusEffect.bleed(2, 4));
        Combatant wrecked = karen();
        wrecked.afflict(StatusEffect.poison(2, 3));
        wrecked.afflict(StatusEffect.bleed(2, 4));
        wrecked.afflict(StatusEffect.stun(1));
        wrecked.afflict(StatusEffect.slow(2, 30));

        assertThat(new Backstab().use(rogue, List.of(fresh), FixedRandom.of(NEUTRAL_ROLL)).totalDamage()).isEqualTo(18);
        assertThat(new Backstab().use(rogue, List.of(poisoned), FixedRandom.of(NEUTRAL_ROLL)).totalDamage())
                .isEqualTo(25);
        assertThat(new Backstab().use(rogue, List.of(suffering), FixedRandom.of(NEUTRAL_ROLL)).totalDamage())
                .isEqualTo(32);
        assertThat(new Backstab().use(rogue, List.of(wrecked), FixedRandom.of(NEUTRAL_ROLL)).totalDamage())
                .isEqualTo(39);
    }

    @Test
    void backstabFromHidingAlwaysCritsAndRevealsTheRogue() {
        rogue.afflict(StatusEffect.hidden(2, 50));

        Hit hit = new Backstab().use(rogue, List.of(karen()), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(hit.damage()).isEqualTo(28);
        assertThat(rogue.has(StatusType.HIDDEN)).isFalse();
    }

    @Test
    void toxicFlaskPoisonsTheWholeCrowd() {
        Combatant first = karen();
        Combatant second = karen();

        SkillResult result = new ToxicFlask().use(rogue, List.of(first, second),
                FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

        assertThat(result.hits()).extracting(Hit::damage).containsExactly(5, 5);
        assertThat(first.getStatuses()).containsExactly(StatusEffect.poison(3, 3));
        assertThat(second.getStatuses()).containsExactly(StatusEffect.poison(3, 3));
        assertThat(new ToxicFlask().inflicts()).contains(StatusType.POISON);
    }

    @Test
    void flashBangBlindsEveryoneItHits() {
        Combatant first = karen();
        Combatant bat = slippery();

        SkillResult result = new FlashBang().use(rogue, List.of(first, bat),
                FixedRandom.of(NEUTRAL_ROLL, 0.1));

        assertThat(result.hits()).extracting(Hit::outcome).containsExactly(HitOutcome.HIT, HitOutcome.MISS);
        assertThat(result.hits().getFirst().damage()).isEqualTo(5);
        assertThat(first.has(StatusType.BLIND)).isTrue();
        assertThat(bat.has(StatusType.BLIND)).isFalse();
        assertThat(new FlashBang().inflicts()).contains(StatusType.BLIND);
    }

    @Test
    void paralyzingDartMayStun() {
        Combatant stunned = karen();
        Combatant fine = karen();

        Hit dart = new ParalyzingDart().use(rogue, List.of(stunned), FixedRandom.of(NEUTRAL_ROLL, 0.1))
                .hits().getFirst();
        new ParalyzingDart().use(rogue, List.of(fine), FixedRandom.of(NEUTRAL_ROLL, 0.9));

        assertThat(dart.damage()).isEqualTo(6);
        assertThat(dart.inflicted()).isEqualTo(StatusEffect.stun(1));
        assertThat(fine.has(StatusType.STUN)).isFalse();
        assertThat(new ParalyzingDart().inflicts()).contains(StatusType.STUN);
    }

    @Test
    void sneakyStabHitsHarderFromHidingAndRevealsTheRogue() {
        Hit open = new SneakyStab().use(rogue, List.of(karen()), FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL))
                .hits().getFirst();
        Hit crit = new SneakyStab().use(rogue, List.of(karen()), FixedRandom.of(0.1, NEUTRAL_ROLL)).hits().getFirst();
        rogue.afflict(StatusEffect.hidden(2, 50));
        Hit hidden = new SneakyStab().use(rogue, List.of(karen()), FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL))
                .hits().getFirst();

        assertThat(open.damage()).isEqualTo(18);
        assertThat(crit.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(hidden.damage()).isEqualTo(28);
        assertThat(rogue.has(StatusType.HIDDEN)).isFalse();
    }

    @Test
    void fromTheShadowEatsDebuffsForDamage() {
        Combatant target = karen();
        target.afflict(StatusEffect.poison(2, 3));
        target.afflict(StatusEffect.bleed(2, 4));
        target.afflict(StatusEffect.pumped(20));

        Hit hit = new FromTheShadow().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.damage()).isEqualTo(34);
        assertThat(target.getHp()).isEqualTo(66);
        assertThat(target.getStatuses()).containsExactly(StatusEffect.pumped(20));
    }

    @Test
    void fromTheShadowExecutesTheWeakAndLeapsToTheNextFoe() {
        Combatant weak = new Combatant("Karen Doge", new CombatStats(100, 10, 10, 2, 2, 0, 0), 35);
        Combatant next = karen();

        SkillResult result = new FromTheShadow().use(rogue, List.of(weak, next),
                FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

        assertThat(result.hits()).extracting(Hit::target).containsExactly(weak, next);
        assertThat(result.hits().getFirst().damage()).isEqualTo(35);
        assertThat(weak.isAlive()).isFalse();
        assertThat(next.getHp()).isEqualTo(92);
    }

    @Test
    void bossesCannotBeExecuted() {
        Combatant boss = new Combatant("Buff Doge", new CombatStats(100, 10, 10, 2, 2, 0, 0), 35).asBoss();

        SkillResult result = new FromTheShadow().use(rogue, List.of(boss, karen()), FixedRandom.of(NEUTRAL_ROLL));

        assertThat(result.hits()).hasSize(1);
        assertThat(boss.getHp()).isEqualTo(17);
        assertThat(boss.isBoss()).isTrue();
    }

    @Test
    void fromTheShadowChainsThroughTheBattle() {
        Combatant cheems = new Combatant("Sneaky", CombatStats.basic(100, 20, 0));
        Combatant first = new Combatant("First", CombatStats.basic(100, 5, 2), 10);
        Combatant second = new Combatant("Second", CombatStats.basic(100, 5, 2));
        Battle battle = new Battle(cheems, List.of(first, second), (foe, target, rng) -> new Bonk(),
                ConstantRandom.NEUTRAL);

        battle.act(new FromTheShadow(), first);

        assertThat(first.isAlive()).isFalse();
        assertThat(second.getHp()).isEqualTo(92);
        assertThat(new FromTheShadow().targeting()).isEqualTo(Targeting.CHAIN);
        assertThatThrownBy(() -> Targeting.SINGLE.validate(List.of(first, second)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shankBleedsAndStacksUpToThreeTimes() {
        Combatant target = karen();

        Hit first = new Shank().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();
        new Shank().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL));
        new Shank().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL));
        Hit fourth = new Shank().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(first.damage()).isEqualTo(12);
        assertThat(first.inflicted()).isEqualTo(StatusEffect.bleed(3, 4));
        assertThat(fourth.inflicted()).isEqualTo(StatusEffect.bleed(3, 12));
        assertThat(new Shank().inflicts()).contains(StatusType.BLEED);
    }

    @Test
    void stealRobsEachEnemyOnlyOnce() {
        Combatant target = karen();

        Hit first = new Steal().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();
        Hit second = new Steal().use(rogue, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(first.damage()).isEqualTo(14);
        assertThat(first.inflicted()).isEqualTo(StatusEffect.robbed());
        assertThat(second.damage()).isEqualTo(14);
        assertThat(second.inflicted()).isNull();
        assertThat(target.getStatuses()).containsExactly(StatusEffect.robbed());
    }

    @Test
    void stealThatMissesStealsNothing() {
        Combatant bat = slippery();

        Hit hit = new Steal().use(rogue, List.of(bat), FixedRandom.of(0.4)).hits().getFirst();

        assertThat(hit.outcome()).isEqualTo(HitOutcome.MISS);
        assertThat(hit.inflicted()).isNull();
        assertThat(bat.has(StatusType.ROBBED)).isFalse();
    }

    @Test
    void enemiesStillNibble() {
        Combatant sharp = new Combatant("Pickpocket", new CombatStats(54, 20, 2, 1, 0, 0, 10));

        Hit nibble = new SneakyNibble().use(sharp, List.of(karen()), FixedRandom.of(0.2, NEUTRAL_ROLL))
                .hits().getFirst();
        SkillResult bites = new DoubleNibble().use(rogue, List.of(karen()), FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

        assertThat(nibble.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(bites.totalDamage()).isEqualTo(22);
        assertThat(SkillType.SNEAKY_NIBBLE.isPlayerSkill()).isFalse();
    }
}
