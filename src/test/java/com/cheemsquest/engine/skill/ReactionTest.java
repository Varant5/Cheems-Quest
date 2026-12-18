package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.ConstantRandom;
import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.combat.Battle;
import com.cheemsquest.engine.combat.RoundResult;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.ResourcePool;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.narration.BattleNarrator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReactionTest {

    private static final double NEUTRAL_ROLL = 0.5;

    private final Combatant wizard = new Combatant("Wizard", new CombatStats(200, 2, 30, 0, 1, 0, 0))
            .fueledBy(ResourcePool.mana(100, 12));

    private static Combatant karen(String name, StatusEffect... statuses) {
        Combatant karen = new Combatant(name, new CombatStats(100, 10, 10, 2, 2, 0, 0));
        for (StatusEffect status : statuses) {
            karen.afflict(status);
        }
        return karen;
    }

    @Test
    void reactionsDependOnTheElementAndTheTargetsStatus() {
        Combatant soaked = karen("Wet", StatusEffect.wet(2));
        Combatant burning = karen("Hot", StatusEffect.burn(2, 3));
        Combatant muddy = karen("Muddy", StatusEffect.wet(2), StatusEffect.slow(2, 60));

        assertThat(Reaction.between(Element.LIGHTNING, soaked)).contains(Reaction.SHOCK);
        assertThat(Reaction.between(Element.LIGHTNING, muddy)).contains(Reaction.ISOLATION);
        assertThat(Reaction.between(Element.WATER, burning)).contains(Reaction.STEAM);
        assertThat(Reaction.between(Element.EARTH, soaked)).contains(Reaction.MUD);
        assertThat(Reaction.between(Element.EARTH, burning)).contains(Reaction.MAGMA);
        assertThat(Reaction.between(Element.FIRE, burning)).contains(Reaction.BLUE_FLAME);
        assertThat(Reaction.between(Element.LIGHTNING, burning)).contains(Reaction.OVERLOAD);
        assertThat(Reaction.between(Element.WATER, soaked)).isEmpty();
        assertThat(Reaction.MAGMA.displayName()).isEqualTo("Magma");
    }

    @Test
    void theOrderOfTheElementsDoesNotMatter() {
        Combatant soaked = karen("Wet", StatusEffect.wet(2));
        Combatant shocked = karen("Zapped", StatusEffect.shocked(2, 25));
        Combatant slowed = karen("Slow", StatusEffect.slow(2, 40));

        assertThat(Reaction.between(Element.WATER, shocked)).contains(Reaction.SHOCK);
        assertThat(Reaction.between(Element.FIRE, soaked)).contains(Reaction.STEAM);
        assertThat(Reaction.between(Element.WATER, slowed)).contains(Reaction.MUD);
        assertThat(Reaction.between(Element.FIRE, slowed)).contains(Reaction.MAGMA);
        assertThat(Reaction.between(Element.EARTH, shocked)).contains(Reaction.ISOLATION);
        assertThat(Reaction.between(Element.FIRE, shocked)).contains(Reaction.OVERLOAD);
        assertThat(Reaction.between(Element.EARTH, slowed)).isEmpty();
        assertThat(Reaction.between(Element.LIGHTNING, shocked)).isEmpty();
        for (Element first : Element.values()) {
            for (Element second : Element.values()) {
                assertThat(Reaction.pair(first, second)).isEqualTo(Reaction.pair(second, first));
            }
        }
    }

    @Test
    void fireOnWaterTurnsToBlindingSteam() {
        Combatant target = karen("Wet", StatusEffect.wet(2));

        Hit hit = new FireBreath().use(wizard, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.reaction()).isEqualTo(Reaction.STEAM);
        assertThat(hit.damage()).isEqualTo(23);
        assertThat(target.has(StatusType.WET)).isFalse();
        assertThat(target.has(StatusType.BLIND)).isTrue();
    }

    @Test
    void reversedEarthAndLightningPairsStillReact() {
        Combatant slowed = karen("Slow", StatusEffect.slow(2, 30));
        Combatant hot = karen("Slow and hot", StatusEffect.slow(2, 30));
        Combatant shocked = karen("Zapped", StatusEffect.shocked(2, 25));

        Hit mud = new WaterSplash().use(wizard, List.of(slowed), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();
        Hit magma = new FireBreath().use(wizard, List.of(hot), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();
        Hit grounded = new EarthSpike().use(wizard, List.of(shocked), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(mud.reaction()).isEqualTo(Reaction.MUD);
        assertThat(slowed.status(StatusType.SLOW)).contains(StatusEffect.slow(2, 60));
        assertThat(magma.reaction()).isEqualTo(Reaction.MAGMA);
        assertThat(hot.power(StatusType.MELTED)).isEqualTo(30);
        assertThat(grounded.reaction()).isEqualTo(Reaction.ISOLATION);
        assertThat(grounded.damage()).isEqualTo(20);
        assertThat(shocked.has(StatusType.SHOCKED)).isFalse();
    }

    @Test
    void overloadExplodesOntoEveryOtherFoe() {
        Combatant struck = karen("Karen 1", StatusEffect.burn(2, 3));
        Combatant bystander = karen("Karen 2");
        Battle battle = new Battle(wizard, List.of(struck, bystander), (foe, target, rng) -> new Bonk(),
                ConstantRandom.NEUTRAL);

        RoundResult round = battle.act(new ThunderStrike(), struck);

        assertThat(struck.getHp()).isEqualTo(100 - 43);
        assertThat(struck.has(StatusType.BURN)).isFalse();
        assertThat(bystander.getHp()).isEqualTo(90);
        assertThat(BattleNarrator.narrate(round)).contains(
                "OVERLOAD! Fire and lightning explode around Karen 1.",
                "Karen 2 is caught in the blast and loses 10 HP.");
    }

    @Test
    void waterOnAShockedFoeShocksItAndEveryWetFriend() {
        Combatant struck = karen("Karen 1", StatusEffect.shocked(2, 25));
        Combatant soaked = karen("Karen 2", StatusEffect.wet(2));
        Battle battle = new Battle(wizard, List.of(struck, soaked), (foe, target, rng) -> new Bonk(),
                ConstantRandom.NEUTRAL);

        battle.act(new WaterSplash(), struck);

        assertThat(struck.getHp()).isEqualTo(100 - 28 - 20);
        assertThat(soaked.getHp()).isEqualTo(80);
        assertThat(struck.has(StatusType.SHOCKED)).isFalse();
        assertThat(struck.has(StatusType.WET)).isFalse();
    }

    @Test
    void magmaHitsHarderKeepsTheFireAndMeltsResistances() {
        Combatant target = karen("Hot", StatusEffect.burn(1, 3));

        Hit hit = new EarthSpike().use(wizard, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.reaction()).isEqualTo(Reaction.MAGMA);
        assertThat(hit.damage()).isEqualTo(60);
        assertThat(target.status(StatusType.BURN)).contains(StatusEffect.burn(2, 3));
        assertThat(target.power(StatusType.MELTED)).isEqualTo(30);
    }

    @Test
    void waterOnFireSteamsForLessDamage() {
        Combatant target = karen("Hot", StatusEffect.burn(2, 3));

        Hit hit = new WaterSplash().use(wizard, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.reaction()).isEqualTo(Reaction.STEAM);
        assertThat(hit.damage()).isEqualTo(20);
        assertThat(target.has(StatusType.BURN)).isFalse();
        assertThat(target.has(StatusType.BLIND)).isTrue();
        assertThat(target.has(StatusType.WET)).isTrue();
    }

    @Test
    void earthTurnsWaterIntoMudAndMudGroundsLightning() {
        Combatant target = karen("Wet", StatusEffect.wet(2));

        Hit mud = new EarthSpike().use(wizard, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();
        Hit zap = new ThunderStrike().use(wizard, List.of(target), FixedRandom.of(NEUTRAL_ROLL, 0.9))
                .hits().getFirst();

        assertThat(mud.reaction()).isEqualTo(Reaction.MUD);
        assertThat(mud.damage()).isEqualTo(40);
        assertThat(zap.reaction()).isEqualTo(Reaction.ISOLATION);
        assertThat(zap.damage()).isEqualTo(17);
        assertThat(target.has(StatusType.WET)).isFalse();
        assertThat(target.power(StatusType.SLOW)).isEqualTo(60);
    }

    @Test
    void blueFlameDoublesTheBurnUpToACap() {
        Combatant warm = karen("Warm", StatusEffect.burn(1, 3));
        Combatant blazing = karen("Blazing", StatusEffect.burn(1, 5));

        Hit hit = new FireBreath().use(wizard, List.of(warm), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();
        new FireBreath().use(wizard, List.of(blazing), FixedRandom.of(NEUTRAL_ROLL));

        assertThat(hit.reaction()).isEqualTo(Reaction.BLUE_FLAME);
        assertThat(hit.damage()).isEqualTo(33);
        assertThat(warm.status(StatusType.BURN)).contains(StatusEffect.burn(2, 6));
        assertThat(blazing.status(StatusType.BURN)).contains(StatusEffect.burn(2, 7));
    }

    @Test
    void plainHitsNeverReact() {
        Combatant target = karen("Wet", StatusEffect.wet(2));

        Hit hit = new StaffHit().use(wizard, List.of(target), FixedRandom.of(NEUTRAL_ROLL)).hits().getFirst();

        assertThat(hit.reaction()).isNull();
        assertThat(target.has(StatusType.WET)).isTrue();
    }

    @Test
    void shockZapsEveryWetEnemyButBossesOnlyALittle() {
        Combatant struck = karen("Karen 1", StatusEffect.wet(2));
        Combatant soaked = karen("Karen 2", StatusEffect.wet(2));
        Combatant dry = karen("Karen 3");
        Combatant boss = karen("Buff Doge", StatusEffect.wet(2)).asBoss();
        Battle battle = new Battle(wizard, List.of(struck, soaked, dry, boss), (foe, target, rng) -> new Bonk(),
                ConstantRandom.NEUTRAL);

        RoundResult round = battle.act(new ThunderStrike(), struck);

        assertThat(struck.getHp()).isEqualTo(100 - 33 - 20);
        assertThat(soaked.getHp()).isEqualTo(80);
        assertThat(dry.getHp()).isEqualTo(100);
        assertThat(boss.getHp()).isEqualTo(92);
        assertThat(soaked.has(StatusType.WET)).isFalse();
        assertThat(BattleNarrator.narrate(round)).contains(
                "SHOCK! Lightning races through the water.",
                "Karen 2 is zapped through the water and loses 20 HP.");
    }

    @Test
    void aShockCanFinishAFoe() {
        Combatant struck = karen("Karen 1", StatusEffect.wet(2));
        Combatant weak = new Combatant("Lil Doge", new CombatStats(100, 1, 1, 0, 0, 0, 0), 10);
        weak.afflict(StatusEffect.wet(2));
        Battle battle = new Battle(wizard, List.of(struck, weak), (foe, target, rng) -> new Bonk(),
                ConstantRandom.NEUTRAL);

        RoundResult round = battle.act(new ThunderStrike(), struck);

        assertThat(weak.isAlive()).isFalse();
        assertThat(BattleNarrator.narrate(round)).contains("Lil Doge is down!");
    }
}
