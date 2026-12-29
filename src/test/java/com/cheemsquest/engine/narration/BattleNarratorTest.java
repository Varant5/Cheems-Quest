package com.cheemsquest.engine.narration;

import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.combat.BattleStatus;
import com.cheemsquest.engine.combat.RoundResult;
import com.cheemsquest.engine.model.BattleEvent;
import com.cheemsquest.engine.model.ChargeBroken;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.PhaseShift;
import com.cheemsquest.engine.model.Reflection;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusTick;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.model.Summon;
import com.cheemsquest.engine.skill.Hit;
import com.cheemsquest.engine.skill.HitOutcome;
import com.cheemsquest.engine.skill.SkillResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

class BattleNarratorTest {

    private final Combatant cheems = new Combatant("Cheems", CombatStats.basic(65, 14, 3));

    private static Combatant enemy(String name, int hp) {
        return new Combatant(name, CombatStats.basic(30, 8, 1), hp);
    }

    @Test
    void narratesRegularHit() {
        Combatant karen = enemy("Wild Karen Doge", 16);

        List<String> lines = BattleNarrator.narrate(new SkillResult("BONK", "Bonk", cheems,
                List.of(new Hit(karen, 14, HitOutcome.HIT))));

        assertThat(lines).containsExactly("Cheems uses Bonk!", "Wild Karen Doge loses 14 HP.");
    }

    @Test
    void onlyTheLastBlowOfTheRoundKnocksDown() {
        Combatant fainted = new Combatant("Cheems", CombatStats.basic(65, 14, 3), 0);
        Combatant karen = enemy("Wild Karen Doge", 30);
        Combatant newYear = enemy("New Year New Me Doge", 30);
        RoundResult round = new RoundResult(List.of(
                new StatusTick(fainted, StatusType.BLEED, 4),
                new SkillResult("BONK", "Bonk", karen, List.of(new Hit(fainted, 9, HitOutcome.HIT))),
                new SkillResult("CARNET_TOSS", "Carnet Toss", newYear, List.of(new Hit(fainted, 3, HitOutcome.HIT)))),
                BattleStatus.DEFEAT);

        assertThat(BattleNarrator.narrate(round)).containsExactly(
                "Cheems bleeds for 4 HP.",
                "Wild Karen Doge uses Bonk!",
                "Cheems loses 9 HP.",
                "New Year New Me Doge uses Carnet Toss!",
                "Cheems loses 3 HP.",
                "Cheems is down!");
    }

    @Test
    void narratesMiss() {
        Combatant karen = enemy("Wild Karen Doge", 30);

        List<String> lines = BattleNarrator.narrate(new SkillResult("BITE", "Bite", cheems, List.of(Hit.miss(karen))));

        assertThat(lines).containsExactly("Cheems uses Bite!", "Wild Karen Doge dodges. Such dodge.");
    }

    @Test
    void narratesCriticalHitThatKnocksTheTargetDown() {
        Combatant karen = enemy("Wild Karen Doge", 0);

        List<String> lines = BattleNarrator.narrate(new SkillResult("BONK", "Bonk", cheems,
                List.of(new Hit(karen, 21, HitOutcome.CRITICAL))));

        assertThat(lines).containsExactly(
                "Cheems uses Bonk!",
                "CRITICAL! Wild Karen Doge loses 21 HP.",
                "Wild Karen Doge is down!");
    }

    @Test
    void zeroDamageOnAFaintedTargetDoesNotAnnounceItAgain() {
        Combatant lilDoge = enemy("Neighbor's Lil Doge", 0);

        List<String> lines = BattleNarrator.narrate(new SkillResult("BONKING_SPIN", "Bonking Spin", cheems,
                List.of(new Hit(lilDoge, 0, HitOutcome.HIT))));

        assertThat(lines).doesNotContain("Neighbor's Lil Doge is down!");
    }

    @Test
    void narratesItemsUsedInAFight() {
        assertThat(BattleNarrator.narrate(new SkillResult("CHEEMSBURGER", "Cheemsburger", cheems,
                List.of(new Hit(cheems, 30, HitOutcome.HEAL)))))
                .containsExactly("Cheems uses Cheemsburger!", "Cheems heals 30 HP. Much yum.");
        assertThat(BattleNarrator.narrate(new SkillResult("LUCKY_DICE", "Lucky Dice", cheems,
                List.of(new Hit(cheems, 0, HitOutcome.LUCK)))))
                .containsExactly("Cheems uses Lucky Dice!", "Cheems feels lucky. The next attack will crit!");
    }

    @Test
    void beatsDescribeWhoDidWhatToWhomInLogOrder() {
        Combatant karen = enemy("Wild Karen Doge", 0);
        RoundResult round = new RoundResult(List.of(
                new SkillResult("TOXIC_DROOL", "Toxic Drool", karen, List.of(
                        new Hit(cheems, 5, HitOutcome.HIT, new StatusEffect(StatusType.POISON, 3, 2)))),
                new SkillResult("BONK", "Bonk", cheems, List.of(new Hit(karen, 20, HitOutcome.CRITICAL))),
                new StatusTick(cheems, StatusType.POISON, 2),
                new PhaseShift(karen, "It is ENRAGED!")),
                BattleStatus.VICTORY);

        List<Beat> beats = BattleNarrator.beats(round);

        assertThat(beats).extracting(Beat::type).containsExactly(
                BeatType.SKILL, BeatType.HIT, BeatType.STATUS, BeatType.SKILL, BeatType.CRITICAL, BeatType.DOWN,
                BeatType.POISON, BeatType.PHASE_SHIFT);
        assertThat(beats).extracting(Beat::actor).containsExactly(karen, karen, karen, cheems, cheems, cheems,
                cheems, karen);
        assertThat(beats).extracting(Beat::target).containsExactly(null, cheems, cheems, null, karen, karen,
                cheems, null);
        assertThat(beats).extracting(Beat::amount).containsExactly(0, 5, 0, 0, 20, 0, 2, 0);
        assertThat(beats).extracting(Beat::skill).containsExactly("TOXIC_DROOL", "TOXIC_DROOL", "TOXIC_DROOL",
                "BONK", "BONK", "BONK", null, null);
        assertThat(beats.get(2).status()).isEqualTo(new StatusEffect(StatusType.POISON, 3, 2));
        assertThat(beats).extracting(Beat::text).isEqualTo(BattleNarrator.narrate(round));
    }

    @Test
    void stunAndLethalPoisonBecomeBeatsOnTheAfflictedCombatant() {
        Combatant karen = enemy("Wild Karen Doge", 0);

        assertThat(BattleNarrator.beats(new StatusTick(karen, StatusType.POISON, 3)))
                .extracting(Beat::type, Beat::actor, Beat::target)
                .containsExactly(
                        tuple(BeatType.POISON, karen, karen),
                        tuple(BeatType.DOWN, karen, karen));
        assertThat(BattleNarrator.beats(new StatusTick(cheems, StatusType.STUN, 0)))
                .extracting(Beat::type)
                .containsExactly(BeatType.STUNNED);
    }

    @Test
    void narratesWholeRoundInOrder() {
        Combatant karen = enemy("Wild Karen Doge", 16);
        RoundResult round = new RoundResult(List.of(
                new SkillResult("BONK", "Bonk", cheems, List.of(new Hit(karen, 14, HitOutcome.HIT))),
                new SkillResult("BITE", "Bite", karen, List.of(Hit.miss(cheems)))),
                BattleStatus.PLAYER_TURN);

        assertThat(BattleNarrator.narrate(round)).containsExactly(
                "Cheems uses Bonk!",
                "Wild Karen Doge loses 14 HP.",
                "Wild Karen Doge uses Bite!",
                "Cheems dodges. Such dodge.");
    }

    @Test
    void narratesInflictedStatuses() {
        Combatant shibe = enemy("Soggy Shibe", 28);

        assertThat(BattleNarrator.narrate(new SkillResult("TOXIC_DROOL", "Toxic Drool", shibe,
                List.of(new Hit(cheems, 5, HitOutcome.HIT, StatusEffect.poison(3, 3)))))).containsExactly(
                "Soggy Shibe uses Toxic Drool!",
                "Cheems loses 5 HP.",
                "Cheems is poisoned for 3 turns! Much sick.");
        assertThat(BattleNarrator.narrate(new SkillResult("HEADBUTT", "Headbutt", shibe,
                List.of(new Hit(cheems, 12, HitOutcome.HIT, StatusEffect.stun(1)))))).containsExactly(
                "Soggy Shibe uses Headbutt!",
                "Cheems loses 12 HP.",
                "Cheems is stunned! Such dizzy.");
    }

    @Test
    void narratesPhaseShiftsVerbatim() {
        assertThat(BattleNarrator.narrate(new PhaseShift(enemy("Abominable Snow Doge", 10), "It is ENRAGED!")))
                .containsExactly("It is ENRAGED!");
    }

    @Test
    void narratesStatusTicks() {
        Combatant karen = enemy("Wild Karen Doge", 0);

        assertThat(BattleNarrator.narrate(new StatusTick(cheems, StatusType.POISON, 3)))
                .containsExactly("Cheems takes 3 poison damage.");
        assertThat(BattleNarrator.narrate(new StatusTick(karen, StatusType.POISON, 2)))
                .containsExactly("Wild Karen Doge takes 2 poison damage.", "Wild Karen Doge is down!");
        assertThat(BattleNarrator.narrate(new StatusTick(cheems, StatusType.STUN, 0)))
                .containsExactly("Cheems is stunned and can't move.");
    }

    @Test
    void narratesElementalAndPassiveTicks() {
        Combatant karen = enemy("Wild Karen Doge", 0);

        assertThat(BattleNarrator.narrate(new StatusTick(cheems, StatusType.BURN, 3)))
                .containsExactly("Cheems burns for 3 HP.");
        assertThat(BattleNarrator.narrate(new StatusTick(karen, StatusType.BURN, 2)))
                .containsExactly("Wild Karen Doge burns for 2 HP.", "Wild Karen Doge is down!");
        assertThat(BattleNarrator.narrate(new StatusTick(karen, StatusType.BLEED, 4)))
                .containsExactly("Wild Karen Doge bleeds for 4 HP.", "Wild Karen Doge is down!");
        assertThat(BattleNarrator.narrate(new StatusTick(cheems, StatusType.SHOCKED, 0)))
                .containsExactly("Cheems twitches from the shock and can't act.");
        assertThat(BattleNarrator.narrate(new StatusTick(cheems, StatusType.WET, 0))).isEmpty();
    }

    @Test
    void narratesReflectedDamage() {
        Combatant alive = enemy("Wild Karen Doge", 20);
        Combatant fainted = enemy("Wild Karen Doge", 0);

        assertThat(BattleNarrator.narrate(new Reflection(cheems, alive, 5)))
                .containsExactly("Wild Karen Doge takes 5 reflected damage.");
        assertThat(BattleNarrator.narrate(new Reflection(cheems, fainted, 5)))
                .containsExactly("Wild Karen Doge takes 5 reflected damage.", "Wild Karen Doge is down!");
    }

    @Test
    void onlyDamagingBlowsCanBeLethalInARound() {
        Combatant fainted = enemy("Wild Karen Doge", 0);
        RoundResult round = new RoundResult(List.of(
                new StatusTick(cheems, StatusType.STUN, 0),
                new SkillResult("BITE", "Bite", cheems, List.of(Hit.miss(fainted), new Hit(fainted, 0, HitOutcome.HIT))),
                new Reflection(cheems, fainted, 0),
                new Reflection(cheems, fainted, 6)),
                BattleStatus.VICTORY);

        assertThat(BattleNarrator.narrate(round)).containsExactly(
                "Cheems is stunned and can't move.",
                "Cheems uses Bite!",
                "Wild Karen Doge dodges. Such dodge.",
                "Wild Karen Doge loses 0 HP.",
                "Wild Karen Doge takes 0 reflected damage.",
                "Wild Karen Doge takes 6 reflected damage.",
                "Wild Karen Doge is down!");
    }

    @Test
    void narratesProteinShakeAndSingleTurnBuffs() {
        assertThat(BattleNarrator.narrate(new SkillResult("PROTEIN_SHAKE", "Protein Shake", cheems,
                List.of(new Hit(cheems, 10, HitOutcome.HEAL))))).containsExactly(
                "Cheems uses Protein Shake!",
                "Cheems heals 10 HP. Much protein. Very gains.");
        assertThat(BattleNarrator.narrate(new SkillResult("WARM_UP", "Warm Up", cheems, List.of(
                new Hit(cheems, 0, HitOutcome.EFFECT, StatusEffect.drowsy(1)),
                new Hit(cheems, 0, HitOutcome.EFFECT, StatusEffect.rage(1, 50)),
                new Hit(cheems, 0, HitOutcome.EFFECT, StatusEffect.haste(1)))))).containsExactly(
                "Cheems uses Warm Up!",
                "Cheems gets drowsy. No more naps next turn.",
                "Cheems is ENRAGED: 50% more damage for 1 turn.",
                "Cheems speeds up! Two moves per turn for the next 1 turn.");
    }

    @Test
    void summonedFanIsStarstruckEvenWithOtherStatuses() {
        Combatant fan = enemy("Fan Doge", 10);
        fan.afflict(StatusEffect.wet(2));
        fan.afflict(StatusEffect.stun(2));

        assertThat(BattleNarrator.narrate(new Summon(cheems, fan, "FAME"))).containsExactly(
                "Fan Doge spots the livestream and joins the fight!",
                "Fan Doge is starstruck by Cheems and can't move.");
    }

    @Test
    void raisedSkeletonClawsOutOfTheFloor() {
        Combatant skeleton = enemy("Skeleton Doge", 10);
        skeleton.afflict(StatusEffect.stun(1));

        assertThat(BattleNarrator.narrate(new Summon(cheems, skeleton, "RAISE_DEAD"))).containsExactly(
                "Skeleton Doge claws its way out of the floor!",
                "Skeleton Doge is still putting its bones back together and can't move.");
    }

    @Test
    void unknownChargeFizzlesUnderItsCode() {
        assertThat(BattleNarrator.narrate(new ChargeBroken(cheems, "MYSTERY")))
                .containsExactly("Cheems loses focus. MYSTERY fizzles out.");
    }

    @Test
    void rejectsUnknownEvents() {
        BattleEvent unknown = () -> cheems;

        assertThatThrownBy(() -> BattleNarrator.narrate(unknown)).isInstanceOf(IllegalArgumentException.class);
    }
}
