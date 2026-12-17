package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.ConstantRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.Resistances;
import com.cheemsquest.engine.model.BattleEvent;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.ExtraAction;
import com.cheemsquest.engine.model.Reflection;
import com.cheemsquest.engine.model.ResourcePool;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusTick;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.narration.BattleNarrator;
import com.cheemsquest.engine.skill.Bonk;
import com.cheemsquest.engine.skill.BorkBolt;
import com.cheemsquest.engine.skill.HitOutcome;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.SkillResult;
import com.cheemsquest.engine.skill.SuchFireball;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StatusMechanicsTest {

    private static final Skill BONK = new Bonk();

    private static Combatant hero(int attack) {
        return new Combatant("Cheems", CombatStats.basic(100, attack, 0));
    }

    private static Combatant doge(int hp, int attack, int defense) {
        return new Combatant("Doge", CombatStats.basic(hp, attack, defense));
    }

    private static Battle battle(Combatant player, Combatant... enemies) {
        return new Battle(player, List.of(enemies), (enemy, target, rng) -> BONK, ConstantRandom.NEUTRAL);
    }

    private static int bonk(Combatant attacker, Combatant target) {
        int before = target.getHp();
        battle(attacker, target).act(BONK, target);
        return before - target.getHp();
    }

    @Test
    void burnHurtsAtTheStartOfEveryTurn() {
        Combatant doge = doge(50, 1, 0);
        doge.afflict(StatusEffect.burn(2, 7));

        List<StatusTick> ticks = doge.startTurn();

        assertThat(ticks).containsExactly(new StatusTick(doge, StatusType.BURN, 7));
        assertThat(doge.getHp()).isEqualTo(43);
        assertThat(doge.getStatuses()).containsExactly(StatusEffect.burn(1, 7));
    }

    @Test
    void shockOnlySkipsTheTurnWhenTheRollHits() {
        Combatant sure = doge(50, 1, 0);
        sure.afflict(StatusEffect.shocked(2, 100));
        Combatant never = doge(50, 1, 0);
        never.afflict(StatusEffect.shocked(2, 0));

        assertThat(sure.startTurn(ConstantRandom.NEUTRAL)).singleElement().satisfies(tick -> {
            assertThat(tick.type()).isEqualTo(StatusType.SHOCKED);
            assertThat(tick.skipsTurn()).isTrue();
        });
        assertThat(never.startTurn(ConstantRandom.NEUTRAL)).isEmpty();
    }

    @Test
    void shockedEnemyLosesItsMove() {
        Combatant cheems = hero(1);
        Combatant doge = doge(500, 30, 0);
        doge.afflict(StatusEffect.shocked(1, 100));

        battle(cheems, doge).act(BONK, doge);

        assertThat(cheems.getHp()).isEqualTo(100);
    }

    @Test
    void armorShredCutsPhysicalDefenseOnly() {
        Combatant shredded = doge(500, 1, 10);
        shredded.afflict(StatusEffect.armorShred(3, 30));

        assertThat(bonk(hero(30), doge(500, 1, 10))).isEqualTo(20);
        assertThat(bonk(hero(30), shredded)).isEqualTo(23);

        Combatant magicTarget = doge(500, 1, 10);
        magicTarget.afflict(StatusEffect.armorShred(3, 30));
        battle(hero(30), magicTarget).act(new BorkBolt(), magicTarget);
        assertThat(magicTarget.getHp()).isEqualTo(500 - 20);
    }

    @Test
    void slowStripsDodgeAndHidingAddsIt() {
        Combatant nimble = new Combatant("Nimble", new CombatStats(100, 1, 1, 0, 0, 60, 0));
        assertThat(bonk(hero(20), nimble)).isZero();

        Combatant slowed = new Combatant("Nimble", new CombatStats(100, 1, 1, 0, 0, 60, 0));
        slowed.afflict(StatusEffect.slow(2, 100));
        assertThat(bonk(hero(20), slowed)).isEqualTo(20);

        Combatant hidden = doge(100, 1, 0);
        hidden.afflict(StatusEffect.hidden(2, 80));
        assertThat(bonk(hero(20), hidden)).isZero();
    }

    @Test
    void protectionCutsIncomingDamage() {
        Combatant shielded = doge(500, 1, 0);
        shielded.afflict(StatusEffect.protectedBy(2, 50));

        assertThat(bonk(hero(30), shielded)).isEqualTo(15);
    }

    @Test
    void rageBoostsOutgoingDamageForSeveralHits() {
        Combatant angry = hero(20);
        angry.afflict(StatusEffect.rage(3, 30));
        Combatant doge = doge(500, 1, 0);
        Battle battle = battle(angry, doge);

        battle.act(BONK, doge);
        battle.act(BONK, doge);

        assertThat(doge.getHp()).isEqualTo(500 - 26 - 26);
    }

    @Test
    void meltingLowersResistances() {
        Combatant cold = new Combatant("Fire Doge", new CombatStats(500, 1, 1, 0, 0, 0, 0, new Resistances(50, 0, 0, 0)));
        cold.afflict(StatusEffect.melted(2, 80));
        Combatant wizard = new Combatant("Wizard", CombatStats.basic(100, 40, 0));

        battle(wizard, cold).act(new SuchFireball(), cold);

        assertThat(cold.getHp()).isEqualTo(500 - 54);
    }

    @Test
    void reflectBouncesDamageBackAtTheAttacker() {
        Combatant cheems = hero(1);
        cheems.afflict(StatusEffect.reflect(2, 50));
        Combatant doge = doge(500, 40, 0);
        Battle battle = battle(cheems, doge);

        RoundResult round = battle.act(BONK, doge);

        assertThat(cheems.getHp()).isEqualTo(60);
        assertThat(doge.getHp()).isEqualTo(500 - 1 - 20);
        assertThat(round.actions()).anySatisfy(event -> assertThat(event).isEqualTo(new Reflection(cheems, doge, 20)));
    }

    @Test
    void reflectCanFinishTheAttacker() {
        Combatant cheems = hero(1);
        cheems.afflict(StatusEffect.reflect(2, 100));
        Combatant doge = doge(41, 40, 0);
        Battle battle = battle(cheems, doge);

        RoundResult round = battle.act(BONK, doge);

        assertThat(round.status()).isEqualTo(BattleStatus.VICTORY);
        assertThat(BattleNarrator.narrate(round)).contains("Doge takes 40 reflected damage.", "Doge is down!");
    }

    @Test
    void hasteGivesTheHeroASecondMoveBeforeTheEnemies() {
        Combatant cheems = hero(10).fueledBy(ResourcePool.stamina(100, 10), 50);
        cheems.afflict(StatusEffect.haste(2));
        cheems.afflict(StatusEffect.poison(3, 5));
        Combatant doge = doge(500, 30, 0);
        Battle battle = battle(cheems, doge);

        RoundResult first = battle.act(BONK, doge);

        assertThat(first.status()).isEqualTo(BattleStatus.PLAYER_TURN);
        assertThat(first.actions()).anyMatch(ExtraAction.class::isInstance);
        assertThat(cheems.getHp()).isEqualTo(95);
        assertThat(cheems.has(StatusType.BONUS_ACTION)).isTrue();
        assertThat(cheems.power(StatusType.HASTE)).isEqualTo(1);

        RoundResult second = battle.act(BONK, doge);

        assertThat(second.actions()).noneMatch(StatusTick.class::isInstance);
        assertThat(cheems.has(StatusType.BONUS_ACTION)).isFalse();
        assertThat(cheems.getHp()).isEqualTo(95 - 30);
        assertThat(cheems.getResource()).isEqualTo(60);
        assertThat(doge.getHp()).isEqualTo(480);
    }

    @Test
    void hasteGrantedThisTurnOnlyKicksInNextTurn() {
        Combatant cheems = hero(10);
        Combatant doge = doge(500, 1, 0);
        Battle battle = battle(cheems, doge);
        Skill sprint = new Skill() {
            @Override
            public String code() {
                return "SPRINT";
            }

            @Override
            public String name() {
                return "Sprint";
            }

            @Override
            public com.cheemsquest.engine.skill.Targeting targeting() {
                return com.cheemsquest.engine.skill.Targeting.SELF;
            }

            @Override
            public SkillResult use(Combatant user, List<Combatant> targets, java.util.random.RandomGenerator rng) {
                user.afflict(StatusEffect.haste(2));
                return new SkillResult(this, user, List.of());
            }
        };

        assertThat(battle.act(sprint).status()).isEqualTo(BattleStatus.PLAYER_TURN);
        assertThat(cheems.has(StatusType.BONUS_ACTION)).isFalse();
        battle.act(BONK, doge);
        assertThat(cheems.has(StatusType.BONUS_ACTION)).isTrue();
        battle.act(BONK, doge);
        battle.act(BONK, doge);
        assertThat(cheems.has(StatusType.BONUS_ACTION)).isTrue();
        assertThat(cheems.has(StatusType.HASTE)).isFalse();
    }

    @Test
    void blindedEnemyWhiffsItsNextAttack() {
        Combatant cheems = hero(1);
        Combatant doge = doge(500, 30, 0);
        doge.afflict(StatusEffect.blind());
        Battle battle = battle(cheems, doge);

        RoundResult round = battle.act(BONK, doge);

        assertThat(cheems.getHp()).isEqualTo(100);
        assertThat(doge.has(StatusType.BLIND)).isFalse();
        assertThat(round.actions()).anySatisfy(event -> {
            assertThat(event).isInstanceOf(SkillResult.class);
            SkillResult result = (SkillResult) event;
            assertThat(result.user()).isSameAs(doge);
            assertThat(result.hits()).allMatch(hit -> hit.outcome() == HitOutcome.BLINDED);
        });
    }

    @Test
    void statusesKnowWhetherTheyHurt() {
        assertThat(List.of(StatusType.BURN, StatusType.WET, StatusType.SLOW, StatusType.SHOCKED,
                StatusType.ARMOR_SHRED, StatusType.MELTED, StatusType.POISON, StatusType.BLEED))
                .allMatch(StatusType::isDebuff);
        assertThat(List.of(StatusType.HIDDEN, StatusType.PROTECTED, StatusType.REFLECT, StatusType.RAGE,
                StatusType.HASTE, StatusType.PUMPED))
                .noneMatch(StatusType::isDebuff);
    }

    @Test
    void bleedStillStacksUpToThreeTimes() {
        Combatant doge = doge(100, 1, 0);
        for (int i = 0; i < 5; i++) {
            doge.afflict(StatusEffect.bleed(3, 4));
        }

        assertThat(doge.power(StatusType.BLEED)).isEqualTo(12);
    }

    @Test
    void everyStatusHasABattleLine() {
        Combatant doge = doge(100, 1, 0);
        for (StatusType type : StatusType.values()) {
            SkillResult result = new SkillResult("TEST", "Test", doge,
                    List.of(com.cheemsquest.engine.skill.Hit.effect(doge, new StatusEffect(type, 1, 10))));
            List<String> lines = BattleNarrator.narrate((BattleEvent) result);
            assertThat(lines).as(type.name()).hasSizeGreaterThan(1);
        }
    }
}
