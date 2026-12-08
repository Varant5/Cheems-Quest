package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.narration.BattleNarrator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MageSkillTest {

    private static final double NEUTRAL_ROLL = 0.5;

    private final Combatant wizard = new Combatant("Wizard", new CombatStats(46, 2, 12, 0, 2, 0, 0));

    private static Combatant armoredKaren() {
        return new Combatant("Karen Doge", new CombatStats(100, 10, 10, 50, 3, 0, 0));
    }

    @ParameterizedTest
    @EnumSource(value = SkillType.class, names = {"BORK_BOLT", "SUCH_FIREBALL", "MUCH_ZAP_STORM", "BRAIN_FREEZE"})
    void mageAttacksAreMagic(SkillType type) {
        assertThat(type.skill().damageType()).isEqualTo(DamageType.MAGIC);
    }

    @Test
    void borkBoltIgnoresPhysicalArmor() {
        Hit hit = new BorkBolt().use(wizard, List.of(armoredKaren()), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.outcome()).isEqualTo(HitOutcome.HIT);
        assertThat(hit.damage()).isEqualTo(9);
    }

    @Test
    void fireballHitsHardButCanFizzle() {
        Hit fizzle = new SuchFireball().use(wizard, List.of(armoredKaren()), FixedRandom.of(0.1)).hits().getFirst();
        Hit boom = new SuchFireball().use(wizard, List.of(armoredKaren()), FixedRandom.of(0.9, NEUTRAL_ROLL))
                .hits().getFirst();

        assertThat(fizzle.outcome()).isEqualTo(HitOutcome.MISS);
        assertThat(boom.damage()).isEqualTo(15);
        assertThat(new SuchFireball().finisher()).isTrue();
    }

    @Test
    void luckyFireballCannotFizzleAndCrits() {
        wizard.bless();

        Hit hit = new SuchFireball().use(wizard, List.of(armoredKaren()), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(hit.damage()).isEqualTo(24);
        assertThat(wizard.isLucky()).isFalse();
    }

    @Test
    void zapStormHitsEveryLivingEnemy() {
        Combatant first = armoredKaren();
        Combatant down = new Combatant("Dead Doge", new CombatStats(10, 1, 1, 0, 0, 0, 0), 0);
        Combatant second = armoredKaren();

        SkillResult result = new MuchZapStorm().use(wizard, List.of(first, down, second),
                FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

        assertThat(result.hits()).extracting(Hit::target).containsExactly(first, second);
        assertThat(result.hits()).extracting(Hit::damage).containsExactly(5, 5);
    }

    @Test
    void brainFreezeOftenStuns() {
        Combatant frozen = armoredKaren();
        Combatant fine = armoredKaren();

        Hit stun = new BrainFreeze().use(wizard, List.of(frozen), FixedRandom.of(NEUTRAL_ROLL, 0.4)).hits().getFirst();
        Hit miss = new BrainFreeze().use(wizard, List.of(fine), FixedRandom.of(NEUTRAL_ROLL, 0.6)).hits().getFirst();

        assertThat(stun.inflicted()).isEqualTo(StatusEffect.stun(1));
        assertThat(frozen.has(StatusType.STUN)).isTrue();
        assertThat(miss.inflicted()).isNull();
        assertThat(fine.getStatuses()).isEmpty();
        assertThat(new BrainFreeze().inflicts()).contains(StatusType.STUN);
    }

    @Test
    void manaNapHealsAQuarterOfMaxHpWithoutUsingLuck() {
        Combatant tired = new Combatant("Wizard", new CombatStats(46, 2, 12, 0, 2, 0, 0), 10);
        tired.bless();

        SkillResult result = new ManaNap().use(tired, List.of(tired), FixedRandom.of());

        assertThat(result.hits()).singleElement().satisfies(hit -> {
            assertThat(hit.outcome()).isEqualTo(HitOutcome.HEAL);
            assertThat(hit.damage()).isEqualTo(12);
        });
        assertThat(tired.getHp()).isEqualTo(22);
        assertThat(tired.isLucky()).isTrue();
        assertThat(new ManaNap().targeting()).isEqualTo(Targeting.SELF);
        assertThat(tired.getStatuses()).containsExactly(StatusEffect.drowsy(1));
        assertThat(new ManaNap().blockedBy()).contains(StatusType.DROWSY);
        assertThat(BattleNarrator.narrate(result)).containsExactly("Wizard uses Mana Nap!", "Wizard heals 12 HP. Much rest.",
                "Wizard gets drowsy. No more naps next turn.");
    }

    @Test
    void manaNapNeverOverheals() {
        Combatant rested = new Combatant("Wizard", new CombatStats(46, 2, 12, 0, 2, 0, 0), 40);

        Hit hit = new ManaNap().use(rested, List.of(rested), FixedRandom.of()).hits().getFirst();

        assertThat(hit.damage()).isEqualTo(6);
        assertThat(rested.getHp()).isEqualTo(46);
    }
}
