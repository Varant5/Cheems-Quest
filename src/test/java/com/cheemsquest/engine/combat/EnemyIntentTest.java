package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.ConstantRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.model.BattleEvent;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.skill.Bite;
import com.cheemsquest.engine.skill.Bonk;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.SkillResult;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EnemyIntentTest {

    private final Combatant cheems = new Combatant("Cheems", CombatStats.basic(500, 1, 50));
    private final Combatant doge = new Combatant("Doge", CombatStats.basic(500, 10, 50));

    private static List<String> skillsUsedBy(Combatant actor, List<BattleEvent> events) {
        return events.stream()
                .filter(event -> event instanceof SkillResult result && result.user() == actor)
                .map(event -> ((SkillResult) event).skill())
                .toList();
    }

    private Battle battleWithPicks(Skill... picks) {
        Deque<Skill> queue = new ArrayDeque<>(List.of(picks));
        return new Battle(cheems, List.of(doge), (enemy, target, rng) -> queue.poll(), ConstantRandom.NEUTRAL);
    }

    @Test
    void enemyUsesTheMoveItAnnouncedAndThenPlansTheNextOne() {
        Battle battle = battleWithPicks(new Bite(), new Bonk(), new Bite());
        battle.planIntents();

        assertThat(doge.getIntent()).contains("BITE");
        assertThat(skillsUsedBy(doge, battle.act(new Bonk(), doge).actions())).containsExactly("BITE");
        assertThat(doge.getIntent()).contains("BONK");
        assertThat(skillsUsedBy(doge, battle.act(new Bonk(), doge).actions())).containsExactly("BONK");
    }

    @Test
    void enemyWithoutAPlanChoosesOnTheSpot() {
        Battle battle = battleWithPicks(new Bonk(), new Bite());

        assertThat(doge.getIntent()).isEmpty();
        assertThat(skillsUsedBy(doge, battle.act(new Bonk(), doge).actions())).containsExactly("BONK");
        assertThat(doge.getIntent()).contains("BITE");
    }

    @Test
    void stunnedEnemyAnnouncesNothing() {
        Battle battle = battleWithPicks(new Bite());
        doge.afflict(StatusEffect.stun(1));

        battle.planIntents();

        assertThat(doge.getIntent()).isEmpty();
    }

    @Test
    void plansSkipMovesThatWillStillBeOnCooldown() {
        Battle battle = battleWithPicks(new Bite());
        doge.startCooldown("BITE", 2);

        battle.planIntents();

        assertThat(doge.getIntent()).isEmpty();
    }

    @Test
    void aMoveWhoseCooldownEndsBeforeTheEnemyActsCanBePlanned() {
        Battle battle = battleWithPicks(new Bite());
        doge.restoreCooldown("BITE", 1);

        battle.planIntents();

        assertThat(doge.getIntent()).contains("BITE");
    }
}
