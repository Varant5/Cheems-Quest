package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.ConstantRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.model.BattleEvent;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.ExtraAction;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusTick;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.model.Summon;
import com.cheemsquest.engine.random.WeightedTable;
import com.cheemsquest.engine.skill.Bonk;
import com.cheemsquest.engine.skill.BorkBolt;
import com.cheemsquest.engine.skill.CarnetToss;
import com.cheemsquest.engine.skill.Fame;
import com.cheemsquest.engine.skill.FlashingLight;
import com.cheemsquest.engine.skill.Hammerfist;
import com.cheemsquest.engine.skill.HitOutcome;
import com.cheemsquest.engine.skill.ManaNap;
import com.cheemsquest.engine.skill.QuickSteps;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.SkillResult;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GymMechanicsTest {

    private static final Skill BONK = new Bonk();
    private static final ConstantRandom FIRST_PICK = new ConstantRandom(0.0);

    private final Combatant cheems = new Combatant("Cheems", CombatStats.basic(500, 20, 2));

    private static Combatant dummy(String name) {
        return new Combatant(name, CombatStats.basic(500, 5, 0));
    }

    private static List<String> skillsUsedBy(Combatant user, List<BattleEvent> events) {
        return events.stream()
                .filter(SkillResult.class::isInstance)
                .map(SkillResult.class::cast)
                .filter(result -> result.user() == user)
                .map(SkillResult::skill)
                .toList();
    }

    private static TacticalEnemyAi firstUsable(Skill... skills) {
        WeightedTable.Builder<Skill> table = WeightedTable.builder();
        for (Skill skill : skills) {
            table.add(skill, 1);
        }
        return new TacticalEnemyAi(table.build());
    }

    @Test
    void quickStepsGivesAnExtraMoveThenRestsForThreeTurns() {
        Combatant fitness = dummy("Fitness Doge");
        Battle battle = new Battle(cheems, List.of(fitness), firstUsable(new QuickSteps(), BONK), FIRST_PICK);

        List<BattleEvent> first = battle.act(BONK, fitness).actions();
        assertThat(skillsUsedBy(fitness, first)).containsExactly("QUICK_STEPS", "BONK");
        assertThat(first).anyMatch(event -> event instanceof ExtraAction extra && extra.actor() == fitness);

        for (int round = 0; round < 3; round++) {
            assertThat(skillsUsedBy(fitness, battle.act(BONK, fitness).actions())).containsExactly("BONK");
        }
        assertThat(skillsUsedBy(fitness, battle.act(BONK, fitness).actions())).containsExactly("QUICK_STEPS", "BONK");
    }

    @Test
    void flashingLightSpoilsOnlyTheNextAttack() {
        Combatant influencer = dummy("Influencer Doge");
        Skill flash = new FlashingLight();
        Battle battle = new Battle(cheems, List.of(influencer), (enemy, target, rng) -> flash, ConstantRandom.NEUTRAL);

        battle.act(BONK, influencer);
        assertThat(cheems.has(StatusType.BLIND)).isTrue();

        battle.act(new ManaNap(), influencer);
        assertThat(cheems.has(StatusType.BLIND)).isTrue();

        int hp = influencer.getHp();
        SkillResult blinded = battle.act(BONK, influencer).skillResults().getFirst();
        assertThat(blinded.hits()).extracting(hit -> hit.outcome())
                .containsExactly(HitOutcome.BLINDED, HitOutcome.EFFECT);
        assertThat(influencer.getHp()).isEqualTo(hp);
        assertThat(cheems.has(StatusType.BLIND)).isFalse();
        assertThat(cheems.has(StatusType.SHADES)).isTrue();

        SkillResult shrugged = battle.act(BONK, influencer).skillResults().get(1);
        assertThat(shrugged.hits()).singleElement()
                .satisfies(hit -> assertThat(hit.outcome()).isEqualTo(HitOutcome.MISS));
        assertThat(cheems.has(StatusType.BLIND)).isFalse();
    }

    @Test
    void fameCallsOneStarstruckFanPerBattle() {
        Combatant influencer = dummy("Influencer Doge");
        PerEnemyAi ai = new PerEnemyAi().assign(influencer, firstUsable(new Fame(), new BorkBolt()));
        List<Combatant> fans = new ArrayList<>();
        Summoner summoner = code -> {
            assertThat(code).isEqualTo("NEW_YEAR_NEW_ME_DOGE");
            Combatant fan = dummy("New Year New Me Doge");
            ai.assign(fan, (enemy, target, rng) -> BONK);
            fans.add(fan);
            return fan;
        };
        Battle battle = new Battle(cheems, List.of(influencer), ai, FIRST_PICK, summoner, false);

        List<BattleEvent> first = battle.act(BONK, influencer).actions();
        assertThat(fans).hasSize(1);
        Combatant fan = fans.getFirst();
        assertThat(battle.getEnemies()).containsExactly(influencer, fan);
        assertThat(battle.isSummonUsed()).isTrue();
        assertThat(fan.has(StatusType.STUN)).isTrue();
        assertThat(first).anyMatch(event -> event instanceof Summon summon && summon.summoned() == fan);

        List<BattleEvent> second = battle.act(BONK, influencer).actions();
        assertThat(skillsUsedBy(influencer, second)).containsExactly("BORK_BOLT");
        assertThat(second).anyMatch(event -> event instanceof StatusTick tick && tick.actor() == fan && tick.skipsTurn());
        assertThat(skillsUsedBy(fan, second)).isEmpty();

        assertThat(skillsUsedBy(fan, battle.act(BONK, influencer).actions())).containsExactly("BONK");
        assertThat(fans).hasSize(1);
    }

    @Test
    void summonCanBeUsedUpBeforeTheBattleStarts() {
        Combatant influencer = dummy("Influencer Doge");
        Battle battle = new Battle(cheems, List.of(influencer), firstUsable(new Fame(), new BorkBolt()), FIRST_PICK,
                Summoner.NONE, true);

        assertThat(skillsUsedBy(influencer, battle.act(BONK, influencer).actions())).containsExactly("BORK_BOLT");
    }

    @Test
    void carnetTossBleedStacksUpToThree() {
        Combatant newYear = new Combatant("New Year New Me Doge", CombatStats.basic(50, 14, 0));
        CarnetToss toss = new CarnetToss();
        List<Integer> bleeding = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            toss.use(newYear, List.of(cheems), ConstantRandom.NEUTRAL);
            bleeding.add(cheems.getStatuses().stream()
                    .filter(effect -> effect.type() == StatusType.BLEED)
                    .mapToInt(StatusEffect::power)
                    .sum());
        }

        assertThat(bleeding).containsExactly(2, 4, 6, 6);
        int hp = cheems.getHp();
        assertThat(cheems.startTurn()).singleElement()
                .satisfies(tick -> assertThat(tick.type()).isEqualTo(StatusType.BLEED));
        assertThat(cheems.getHp()).isEqualTo(hp - 6);
    }

    @Test
    void hammerfistStunsBothAndLeavesTheUserWideOpen() {
        Combatant upper = new Combatant("Upperpart Doge", new CombatStats(500, 21, 5, 0, 0, 100, 0));

        SkillResult fist = new Hammerfist().use(upper, List.of(cheems), new ConstantRandom(0.4));

        assertThat(fist.hits()).hasSize(3);
        assertThat(cheems.has(StatusType.STUN)).isTrue();
        assertThat(upper.has(StatusType.STUN)).isTrue();
        assertThat(upper.has(StatusType.VULNERABLE)).isTrue();

        SkillResult counter = BONK.use(cheems, List.of(upper), ConstantRandom.NEUTRAL);
        assertThat(counter.hits().getFirst().outcome()).isEqualTo(HitOutcome.CRITICAL);
        assertThat(upper.has(StatusType.VULNERABLE)).isFalse();
        assertThat(BONK.use(cheems, List.of(upper), ConstantRandom.NEUTRAL).hits().getFirst().outcome())
                .isEqualTo(HitOutcome.MISS);
    }

    @Test
    void vulnerableAndBlindDoNotWearOffWithTime() {
        cheems.afflict(StatusEffect.blind());
        cheems.afflict(StatusEffect.vulnerable());

        cheems.startTurn();
        cheems.startTurn();

        assertThat(cheems.has(StatusType.BLIND)).isTrue();
        assertThat(cheems.has(StatusType.VULNERABLE)).isTrue();
    }
}
