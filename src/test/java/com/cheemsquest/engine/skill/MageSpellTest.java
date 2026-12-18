package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.attribute.Resistances;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.ResourcePool;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MageSpellTest {

    private static final double NEUTRAL_ROLL = 0.5;

    private final Combatant wizard = new Combatant("Wizard", new CombatStats(60, 2, 30, 0, 1, 0, 0))
            .fueledBy(ResourcePool.mana(100, 12), 50);

    private static Combatant karen() {
        return new Combatant("Karen Doge", new CombatStats(100, 10, 10, 2, 2, 0, 0));
    }

    @ParameterizedTest
    @CsvSource({
            "FIRE_BREATH, FIRE", "FLAME_CIRCLE, FIRE", "WATER_SPLASH, WATER", "STORM, WATER",
            "EARTH_SPIKE, EARTH", "SAND_STORM, EARTH", "EARTHQUAKE, EARTH", "THUNDER_STRIKE, LIGHTNING",
            "CHAIN_LIGHTNING, LIGHTNING"
    })
    void everyElementalSpellIsMagicOfItsElement(SkillType type, Element element) {
        assertThat(type.skill().damageType()).isEqualTo(DamageType.MAGIC);
        assertThat(type.skill().element()).contains(element);
    }

    @Test
    void staffHitGivesManaBackOnAHit() {
        Hit hit = new StaffHit().use(wizard, List.of(karen()), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.damage()).isEqualTo(28);
        assertThat(wizard.getResource()).isEqualTo(53);
        assertThat(new StaffHit().element()).isEmpty();
    }

    @Test
    void staffHitThatMissesGivesNothingBack() {
        Combatant bat = new Combatant("Cave Bat", new CombatStats(100, 10, 10, 2, 2, 50, 0));

        new StaffHit().use(wizard, List.of(bat), FixedRandom.of(0.1));

        assertThat(wizard.getResource()).isEqualTo(50);
    }

    @Test
    void fireBreathBurns() {
        Combatant target = karen();

        Hit hit = new FireBreath().use(wizard, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.damage()).isEqualTo(34);
        assertThat(hit.inflicted()).isEqualTo(StatusEffect.burn(2, 3));
        assertThat(new FireBreath().inflicts()).contains(StatusType.BURN);
        assertThat(new FireBreath().cost()).isEqualTo(25);
    }

    @Test
    void flameCircleBurnsEveryoneBriefly() {
        Combatant first = karen();
        Combatant second = karen();

        SkillResult result = new FlameCircle().use(wizard, List.of(first, second),
                FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

        assertThat(result.hits()).extracting(Hit::damage).containsExactly(13, 13);
        assertThat(second.getStatuses()).containsExactly(StatusEffect.burn(1, 3));
    }

    @Test
    void waterSoaksOneOrEveryone() {
        Combatant splashed = karen();
        Combatant first = karen();
        Combatant second = karen();

        Hit splash = new WaterSplash().use(wizard, List.of(splashed), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();
        SkillResult storm = new Storm().use(wizard, List.of(first, second), FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL));

        assertThat(splash.damage()).isEqualTo(28);
        assertThat(splashed.getStatuses()).containsExactly(StatusEffect.wet(2));
        assertThat(storm.hits()).extracting(Hit::damage).containsExactly(17, 17);
        assertThat(first.has(StatusType.WET)).isTrue();
        assertThat(second.has(StatusType.WET)).isTrue();
    }

    @Test
    void earthSpikePiercesDefenseAndResistance() {
        Combatant rock = new Combatant("Gargoyle", new CombatStats(100, 10, 10, 2, 2, 0, 0)
                .withResistances(new Resistances(0, 0, 50, 0)));

        Hit plain = new EarthSpike().use(wizard, List.of(karen()), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();
        Hit resisted = new EarthSpike().use(wizard, List.of(rock), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(plain.damage()).isEqualTo(40);
        assertThat(resisted.damage()).isEqualTo(25);
        assertThat(plain.inflicted()).isNull();
    }

    @Test
    void sandStormSlowsEveryone() {
        Combatant target = karen();

        Hit hit = new SandStorm().use(wizard, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.damage()).isEqualTo(14);
        assertThat(target.getStatuses()).containsExactly(StatusEffect.slow(2, 40));
    }

    @Test
    void earthquakeWindsUpThenShakesEveryone() {
        Earthquake quake = new Earthquake();
        Combatant first = karen();
        Combatant second = karen();

        SkillResult windUp = quake.use(wizard, List.of(first, second), FixedRandom.of());
        SkillResult release = quake.use(wizard, List.of(first, second), FixedRandom.of(NEUTRAL_ROLL, 0.1, NEUTRAL_ROLL, 0.9));

        assertThat(windUp.charging()).isTrue();
        assertThat(windUp.hits()).isEmpty();
        assertThat(release.hits()).extracting(Hit::damage).containsExactly(36, 36);
        assertThat(first.has(StatusType.STUN)).isTrue();
        assertThat(second.has(StatusType.STUN)).isFalse();
        assertThat(quake.inflicts()).contains(StatusType.STUN);
        assertThat(quake.element()).contains(Element.EARTH);
    }

    @Test
    void thunderStrikeMayShock() {
        Combatant shocked = karen();
        Combatant fine = karen();

        Hit zap = new ThunderStrike().use(wizard, List.of(shocked), FixedRandom.of(NEUTRAL_ROLL, 0.1))
                .hits().getFirst();
        Hit miss = new ThunderStrike().use(wizard, List.of(fine), FixedRandom.of(NEUTRAL_ROLL, 0.9))
                .hits().getFirst();

        assertThat(zap.damage()).isEqualTo(34);
        assertThat(zap.inflicted()).isEqualTo(StatusEffect.shocked(2, 25));
        assertThat(miss.inflicted()).isNull();
        assertThat(new ThunderStrike().inflicts()).contains(StatusType.SHOCKED);
    }

    @Test
    void chainLightningFadesWithEveryJump() {
        Combatant first = karen();
        Combatant second = karen();
        Combatant third = karen();
        Combatant down = new Combatant("Lil Doge", new CombatStats(10, 1, 1, 0, 0, 0, 0), 0);

        SkillResult result = new ChainLightning().use(wizard, List.of(first, down, second, third),
                FixedRandom.of(NEUTRAL_ROLL, NEUTRAL_ROLL, NEUTRAL_ROLL));

        assertThat(result.hits()).extracting(Hit::target).containsExactly(first, second, third);
        assertThat(result.hits()).extracting(Hit::damage).containsExactly(28, 19, 13);
        assertThat(new ChainLightning().targeting()).isEqualTo(Targeting.CHAIN);
    }

    @Test
    void lightningSpeedGrantsTwoDoubleTurns() {
        LightningSpeed speed = new LightningSpeed();
        assertThat(speed.usefulFor(wizard)).isTrue();

        Hit hit = speed.use(wizard, List.of(wizard), FixedRandom.of()).hits().getFirst();

        assertThat(hit.inflicted()).isEqualTo(StatusEffect.haste(2));
        assertThat(wizard.power(StatusType.HASTE)).isEqualTo(2);
        assertThat(speed.usefulFor(wizard)).isFalse();
    }
}
