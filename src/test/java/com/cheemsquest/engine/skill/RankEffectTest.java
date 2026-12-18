package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.model.Charge;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.ResourcePool;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.skilltree.Talent;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RankEffectTest {

    private static final double NEUTRAL_ROLL = 0.5;

    private static Combatant fighter(String skill, int rank) {
        return new Combatant("Cheems", new CombatStats(100, 20, 0, 2, 0, 0, 0)).withRanks(Map.of(skill, rank));
    }

    private static Combatant wizard(String skill, int rank) {
        return new Combatant("Wizard", new CombatStats(100, 2, 30, 0, 1, 0, 0))
                .fueledBy(ResourcePool.mana(100, 12), 50)
                .withRanks(Map.of(skill, rank));
    }

    private static Combatant karen() {
        return new Combatant("Karen Doge", new CombatStats(100, 10, 10, 2, 2, 0, 0));
    }

    private static Hit first(SkillResult result) {
        return result.hits().getFirst();
    }

    @Test
    void everyPlayerSkillDescribesEachRankAboveTheFirst() {
        Arrays.stream(SkillType.values())
                .filter(SkillType::isPlayerSkill)
                .forEach(type -> {
                    Talent talent = Talent.forSkill(type).orElseThrow();
                    assertThat(type.skill().rankBonuses()).as(type.name()).hasSize(talent.maxRank() - 1);
                });
    }

    @Test
    void ranksOutsideTheTableUseTheNearestOne() {
        assertThat(Ranks.of(0, 1, 2, 3)).isEqualTo(1);
        assertThat(Ranks.of(7, 1, 2, 3)).isEqualTo(3);
        assertThat(Ranks.of(2, 0.1, 0.2)).isEqualTo(0.2);
    }

    @Test
    void warriorRanksSharpenTheBasics() {
        Hit bonk = first(new Bonk().use(fighter("BONK", 3), List.of(karen()), FixedRandom.of(0.05, NEUTRAL_ROLL)));
        Hit bite = first(new Bite().use(fighter("BITE", 3), List.of(karen()), FixedRandom.of(0.15, NEUTRAL_ROLL)));
        Hit missed = first(new Bite().use(fighter("BITE", 1), List.of(karen()), FixedRandom.of(0.15)));
        Combatant doomed = new Combatant("Lil Doge", new CombatStats(100, 1, 1, 0, 0, 0, 0), 5);
        SkillResult stonks = new Stonks().use(fighter("STONKS", 3), List.of(doomed), FixedRandom.of(NEUTRAL_ROLL));

        assertThat(bonk.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(bite.outcome()).isEqualTo(HitOutcome.HIT);
        assertThat(missed.outcome()).isEqualTo(HitOutcome.MISS);
        assertThat(stonks.gold()).isEqualTo(20);
        assertThat(new BonkingSpin().cost(3)).isEqualTo(20);
        assertThat(new BonkingSpin().costFor(fighter("BONKING_SPIN", 2))).isEqualTo(25);
    }

    @Test
    void warriorRanksStrengthenStatuses() {
        Combatant stunned = karen();
        Combatant shredded = karen();
        Combatant raging = fighter("RAGE", 3);

        new StunningRespect().use(fighter("STUNNING_RESPECT", 3), List.of(stunned), FixedRandom.of(NEUTRAL_ROLL, 0.85));
        new Breakthrough().use(fighter("BREAKTHROUGH", 3), List.of(shredded), FixedRandom.of(NEUTRAL_ROLL));
        new Rage().use(raging, List.of(raging), FixedRandom.of());

        assertThat(stunned.has(StatusType.STUN)).isTrue();
        assertThat(shredded.status(StatusType.ARMOR_SHRED)).contains(StatusEffect.armorShred(3, 40));
        assertThat(raging.status(StatusType.RAGE)).contains(StatusEffect.rage(4, 45));
    }

    @Test
    void chargedWarriorSkillsGrowWithRank() {
        DemolishingStrike strike = new DemolishingStrike();
        Combatant crusher = fighter("DEMOLISHING_STRIKE", 3);
        Combatant target = karen();
        Reflecting reflecting = new Reflecting();
        Combatant guard = fighter("REFLECTING", 3);
        Combatant attacker = karen();

        Hit crush = first(strike.release(crusher, List.of(target), Charge.start("DEMOLISHING_STRIKE"),
                FixedRandom.of(NEUTRAL_ROLL, 0.1)));
        Hit brace = first(reflecting.windUp(guard, 1, FixedRandom.of()));
        Hit payback = first(reflecting.release(guard, List.of(attacker), new Charge("REFLECTING", 1, 10),
                FixedRandom.of(NEUTRAL_ROLL)));

        assertThat(strike.penetrationPercent(2)).isEqualTo(45);
        assertThat(crush.inflicted()).isEqualTo(StatusEffect.stun(1));
        assertThat(brace.inflicted()).isEqualTo(StatusEffect.protectedBy(1, 70));
        assertThat(payback.damage()).isEqualTo(11 + 20);
    }

    @Test
    void mageRankTwoExtendsEveryElement() {
        Combatant burnt = karen();
        Combatant circled = karen();
        Combatant soaked = karen();
        Combatant sanded = karen();
        Combatant quaked = karen();
        Combatant zapped = karen();
        Combatant mage = wizard("STAFF_HIT", 2);

        new StaffHit().use(mage, List.of(karen()), FixedRandom.of(NEUTRAL_ROLL));
        new FireBreath().use(wizard("FIRE_BREATH", 2), List.of(burnt), FixedRandom.of(NEUTRAL_ROLL));
        new FlameCircle().use(wizard("FLAME_CIRCLE", 2), List.of(circled), FixedRandom.of(NEUTRAL_ROLL));
        new WaterSplash().use(wizard("WATER_SPLASH", 2), List.of(soaked), FixedRandom.of(NEUTRAL_ROLL));
        new SandStorm().use(wizard("SAND_STORM", 2), List.of(sanded), FixedRandom.of(NEUTRAL_ROLL));
        new Earthquake().release(wizard("EARTHQUAKE", 2), List.of(quaked), Charge.start("EARTHQUAKE"),
                FixedRandom.of(NEUTRAL_ROLL, 0.5));
        new ThunderStrike().use(wizard("THUNDER_STRIKE", 2), List.of(zapped), FixedRandom.of(NEUTRAL_ROLL, 0.45));

        assertThat(mage.getResource()).isEqualTo(55);
        assertThat(burnt.status(StatusType.BURN).orElseThrow().turns()).isEqualTo(3);
        assertThat(circled.status(StatusType.BURN).orElseThrow().turns()).isEqualTo(2);
        assertThat(soaked.status(StatusType.WET)).contains(StatusEffect.wet(3));
        assertThat(sanded.status(StatusType.SLOW).orElseThrow().turns()).isEqualTo(3);
        assertThat(quaked.has(StatusType.STUN)).isTrue();
        assertThat(zapped.has(StatusType.SHOCKED)).isTrue();
        assertThat(new Storm().cost(2)).isEqualTo(30);
        assertThat(new LightningSpeed().cost(2)).isEqualTo(25);
        assertThat(new EarthSpike().penetrationPercent(2)).isEqualTo(40);
    }

    @Test
    void chainLightningFadesSlowerAtRankTwo() {
        Combatant storm = new Combatant("Wizard", new CombatStats(100, 2, 40, 0, 1, 0, 0))
                .withRanks(Map.of("CHAIN_LIGHTNING", 2));

        SkillResult chain = new ChainLightning().use(storm, List.of(karen(), karen()),
                FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

        assertThat(chain.hits()).extracting(Hit::damage).containsExactly(44, 37);
    }

    @Test
    void rogueRanksSpeedUpTheBasics() {
        Combatant cut = karen();
        new ClawSwipe().use(fighter("CLAW_SWIPE", 3), List.of(cut), FixedRandom.of(NEUTRAL_ROLL, 0.45));
        SkillResult taps = new DoubleTap().use(fighter("DOUBLE_TAP", 3), List.of(karen()),
                FixedRandom.of(0.05, NEUTRAL_ROLL, 0.5, NEUTRAL_ROLL));
        Hit fast = first(new FastAttack().use(fighter("FAST_ATTACK", 2), List.of(karen()),
                FixedRandom.of(NEUTRAL_ROLL)));
        Combatant shadow = fighter("IN_THE_SHADOW", 3);
        new InTheShadow().use(shadow, List.of(shadow), FixedRandom.of());

        assertThat(cut.has(StatusType.BLEED)).isTrue();
        assertThat(taps.hits()).extracting(Hit::outcome).containsExactly(HitOutcome.CRITICAL, HitOutcome.HIT);
        assertThat(new DoubleTap().cost(2)).isEqualTo(10);
        assertThat(fast.damage()).isEqualTo(19);
        assertThat(new FastAttack().cost(3)).isEqualTo(20);
        assertThat(shadow.status(StatusType.HIDDEN)).contains(StatusEffect.hidden(3, 40));
    }

    @Test
    void rogueRanksDeepenTheDebuffs() {
        Combatant wrecked = karen();
        wrecked.afflict(StatusEffect.poison(2, 3));
        wrecked.afflict(StatusEffect.bleed(2, 4));
        wrecked.afflict(StatusEffect.stun(1));
        wrecked.afflict(StatusEffect.slow(2, 30));
        Combatant poisoned = karen();
        Combatant shanked = karen();
        Combatant darted = karen();

        Hit backstab = first(new Backstab().use(fighter("BACKSTAB", 3), List.of(wrecked), FixedRandom.of(NEUTRAL_ROLL)));
        new ToxicFlask().use(fighter("TOXIC_FLASK", 3), List.of(poisoned), FixedRandom.of(NEUTRAL_ROLL));
        new Shank().use(fighter("SHANK", 3), List.of(shanked), FixedRandom.of(NEUTRAL_ROLL));
        new ParalyzingDart().use(fighter("PARALYZING_DART", 3), List.of(darted), FixedRandom.of(NEUTRAL_ROLL, 0.9));
        Hit flash = first(new FlashBang().use(fighter("FLASH_BANG", 3), List.of(karen()), FixedRandom.of(NEUTRAL_ROLL)));

        assertThat(backstab.damage()).isEqualTo(71);
        assertThat(poisoned.status(StatusType.POISON)).contains(StatusEffect.poison(4, 4));
        assertThat(shanked.status(StatusType.BLEED)).contains(StatusEffect.bleed(4, 6));
        assertThat(darted.has(StatusType.STUN)).isTrue();
        assertThat(flash.damage()).isEqualTo(12);
        assertThat(new FlashBang().cost(2)).isEqualTo(25);
    }

    @Test
    void rogueRanksMakeTheShadowDeadlier() {
        Combatant sneaky = fighter("SNEAKY_STAB", 3);
        sneaky.afflict(StatusEffect.hidden(2, 30));
        Hit stab = first(new SneakyStab().use(sneaky, List.of(karen()), FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL)));
        Combatant weak = new Combatant("Karen Doge", new CombatStats(100, 10, 10, 2, 2, 0, 0), 43);
        Combatant next = karen();

        SkillResult shadow = new FromTheShadow().use(fighter("FROM_THE_SHADOW", 3), List.of(weak, next),
                FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

        assertThat(stab.damage()).isEqualTo(50);
        assertThat(weak.isAlive()).isFalse();
        assertThat(shadow.hits().getLast().damage()).isEqualTo(18);
    }
}
