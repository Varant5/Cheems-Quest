package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.item.GearRequirement;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WarriorSkillTest {

    private static final double NEUTRAL_ROLL = 0.5;

    private final Combatant cheems = new Combatant("Cheems", new CombatStats(100, 20, 0, 2, 0, 0, 0));

    private static Combatant karen() {
        return new Combatant("Karen Doge", new CombatStats(100, 10, 10, 2, 2, 0, 0));
    }

    @Test
    void breakthroughIgnoresArmorAndShredsIt() {
        Combatant target = karen();

        Hit hit = new Breakthrough().use(cheems, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.damage()).isEqualTo(17);
        assertThat(hit.inflicted()).isEqualTo(StatusEffect.armorShred(2, 20));
        assertThat(target.power(StatusType.ARMOR_SHRED)).isEqualTo(20);
    }

    @Test
    void breakthroughShredsNothingWhenDodged() {
        Combatant slippery = new Combatant("Cave Bat", new CombatStats(100, 10, 10, 2, 2, 50, 0));

        Hit hit = new Breakthrough().use(cheems, List.of(slippery), FixedRandom.of(0.1)).hits().getFirst();

        assertThat(hit.outcome()).isEqualTo(HitOutcome.MISS);
        assertThat(slippery.has(StatusType.ARMOR_SHRED)).isFalse();
    }

    @Test
    void rageBoostsTheNextBonks() {
        Rage rage = new Rage();
        assertThat(rage.usefulFor(cheems)).isTrue();

        SkillResult result = rage.use(cheems, List.of(cheems), FixedRandom.of(NEUTRAL_ROLL));
        Hit bonk = new Bonk().use(cheems, List.of(karen()), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(result.hits().getFirst().inflicted()).isEqualTo(StatusEffect.rage(3, 35));
        assertThat(bonk.damage()).isEqualTo(25);
        assertThat(rage.usefulFor(cheems)).isFalse();
    }

    @Test
    void demolishingStrikeWindsUpThenCrushes() {
        DemolishingStrike strike = new DemolishingStrike();
        Combatant target = karen();

        SkillResult windUp = strike.use(cheems, List.of(target), FixedRandom.of(NEUTRAL_ROLL));
        SkillResult release = strike.use(cheems, List.of(target), FixedRandom.of(NEUTRAL_ROLL));

        assertThat(windUp.charging()).isTrue();
        assertThat(windUp.hits()).isEmpty();
        assertThat(release.hits().getFirst().damage()).isEqualTo(51);
        assertThat(cheems.getCharge()).isEmpty();
    }

    @Test
    void reflectingBlocksThenReturnsWhatItTook() {
        Reflecting reflecting = new Reflecting();
        Combatant target = karen();

        SkillResult windUp = reflecting.use(cheems, List.of(target), FixedRandom.of(NEUTRAL_ROLL));
        cheems.absorbIntoCharge(20);
        Hit payback = reflecting.use(cheems, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(windUp.hits().getFirst().inflicted()).isEqualTo(StatusEffect.protectedBy(1, 50));
        assertThat(payback.damage()).isEqualTo(8 + 30);
        assertThat(target.getHp()).isEqualTo(62);
    }

    @Test
    void reflectedDamageLandsEvenWhenTheBashMisses() {
        Reflecting reflecting = new Reflecting();
        Combatant slippery = new Combatant("Cave Bat", new CombatStats(100, 10, 10, 2, 2, 50, 0));

        reflecting.use(cheems, List.of(slippery), FixedRandom.of(NEUTRAL_ROLL));
        cheems.absorbIntoCharge(10);
        Hit payback = reflecting.use(cheems, List.of(slippery), FixedRandom.of(0.1)).hits().getFirst();

        assertThat(payback.outcome()).isEqualTo(HitOutcome.HIT);
        assertThat(payback.damage()).isEqualTo(15);
    }

    @Test
    void reflectingWithNothingStoredIsJustABash() {
        Reflecting reflecting = new Reflecting();
        Combatant target = karen();

        reflecting.use(cheems, List.of(target), FixedRandom.of(NEUTRAL_ROLL));
        Hit bash = reflecting.use(cheems, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(bash.damage()).isEqualTo(8);
    }

    @Test
    void gearSkillsNameTheirGear() {
        assertThat(new StunningRespect().requires()).contains(GearRequirement.SHIELD);
        assertThat(new Reflecting().requires()).contains(GearRequirement.SHIELD);
        assertThat(new DemolishingStrike().requires()).contains(GearRequirement.TWO_HANDED_WEAPON);
        assertThat(new Breakthrough().requires()).isEmpty();
        assertThat(new Rage().requires()).isEmpty();
    }
}
