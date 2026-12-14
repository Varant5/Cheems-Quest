package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.ConstantRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.random.WeightedTable;
import com.cheemsquest.engine.skill.Bonk;
import com.cheemsquest.engine.skill.Flex;
import com.cheemsquest.engine.skill.HitOutcome;
import com.cheemsquest.engine.skill.LegDayStomp;
import com.cheemsquest.engine.skill.ProteinShake;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.SkillResult;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BuffDogeBossTest {

    private static final Skill BONK = new Bonk();
    private static final Skill FLEX = new Flex();
    private static final Skill SHAKE = new ProteinShake();

    private final Combatant cheems = new Combatant("Cheems", CombatStats.basic(500, 20, 0));

    private static Combatant buffDoge(int hp) {
        return new Combatant("Buff Doge", CombatStats.basic(140, 20, 0), hp);
    }

    @Test
    void flexPumpsOnlyTheNextHit() {
        Combatant buff = buffDoge(140);

        FLEX.use(buff, List.of(buff), ConstantRandom.NEUTRAL);
        assertThat(buff.has(StatusType.PUMPED)).isTrue();

        int pumped = BONK.use(buff, List.of(cheems), ConstantRandom.NEUTRAL).hits().getFirst().damage();
        int normal = BONK.use(buff, List.of(cheems), ConstantRandom.NEUTRAL).hits().getFirst().damage();

        assertThat(pumped).isEqualTo(32);
        assertThat(normal).isEqualTo(20);
        assertThat(buff.has(StatusType.PUMPED)).isFalse();
    }

    @Test
    void pumpedLastsUntilBuffDogeActuallySwings() {
        Combatant buff = buffDoge(140);
        FLEX.use(buff, List.of(buff), ConstantRandom.NEUTRAL);

        buff.startTurn();
        buff.startTurn();

        assertThat(buff.has(StatusType.PUMPED)).isTrue();
    }

    @Test
    void proteinShakeHealsAFifthAndOnlyWhenHurt() {
        Combatant fresh = buffDoge(140);
        Combatant hurt = buffDoge(60);

        assertThat(SHAKE.usefulFor(fresh)).isFalse();
        assertThat(SHAKE.usefulFor(hurt)).isTrue();
        SkillResult shake = SHAKE.use(hurt, List.of(hurt), ConstantRandom.NEUTRAL);

        assertThat(shake.hits().getFirst().outcome()).isEqualTo(HitOutcome.HEAL);
        assertThat(hurt.getHp()).isEqualTo(88);
    }

    @Test
    void tacticalBuffDogeNeitherFlexesTwiceNorDrinksAtFullHp() {
        Combatant buff = buffDoge(140);
        TacticalEnemyAi ai = new TacticalEnemyAi(WeightedTable.<Skill>builder()
                .add(FLEX, 1).add(SHAKE, 1).add(BONK, 1).build());

        assertThat(ai.chooseSkill(buff, cheems, new ConstantRandom(0.0))).isSameAs(FLEX);
        FLEX.use(buff, List.of(buff), ConstantRandom.NEUTRAL);
        assertThat(ai.chooseSkill(buff, cheems, new ConstantRandom(0.0))).isSameAs(BONK);
    }

    @Test
    void proteinShakeRestsForFourTurns() {
        Combatant buff = buffDoge(40);
        TacticalEnemyAi ai = new TacticalEnemyAi(WeightedTable.<Skill>builder().add(SHAKE, 1).add(BONK, 1).build());
        Combatant weakling = new Combatant("Cheems", CombatStats.basic(500, 1, 0));
        Battle battle = new Battle(weakling, List.of(buff), ai, new ConstantRandom(0.0));

        List<String> used = new ArrayList<>();
        for (int round = 0; round < 6; round++) {
            battle.act(BONK, buff).skillResults().stream()
                    .filter(result -> result.user() == buff)
                    .forEach(result -> used.add(result.skill()));
        }

        assertThat(used).containsExactly("PROTEIN_SHAKE", "BONK", "BONK", "BONK", "BONK", "PROTEIN_SHAKE");
    }

    @Test
    void legDayStompCanStun() {
        Combatant buff = buffDoge(60);

        SkillResult stomp = new LegDayStomp().use(buff, List.of(cheems), new ConstantRandom(0.3));

        assertThat(stomp.hits().getFirst().damage()).isEqualTo(27);
        assertThat(cheems.has(StatusType.STUN)).isTrue();
    }
}
