package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.ConstantRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.model.Charge;
import com.cheemsquest.engine.model.ChargeBroken;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.ResourcePool;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.narration.BattleNarrator;
import com.cheemsquest.engine.skill.Bonk;
import com.cheemsquest.engine.skill.ChargedSkill;
import com.cheemsquest.engine.skill.Hit;
import com.cheemsquest.engine.skill.HitOutcome;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.SkillResult;
import com.cheemsquest.engine.skill.Targeting;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.random.RandomGenerator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChargedSkillTest {

    private static final Skill BONK = new Bonk();

    static final class Smash implements ChargedSkill {

        private final int turns;

        Smash(int turns) {
            this.turns = turns;
        }

        @Override
        public String code() {
            return "SMASH";
        }

        @Override
        public String name() {
            return "Smash";
        }

        @Override
        public Targeting targeting() {
            return Targeting.SINGLE;
        }

        @Override
        public int cost() {
            return 30;
        }

        @Override
        public int chargeTurns() {
            return turns;
        }

        @Override
        public SkillResult windUp(Combatant user, int stage, RandomGenerator rng) {
            StatusEffect exposed = StatusEffect.vulnerable();
            user.afflict(exposed);
            return new SkillResult(this, user, List.of(Hit.effect(user, exposed)));
        }

        @Override
        public SkillResult release(Combatant user, List<Combatant> targets, Charge charge, RandomGenerator rng) {
            Combatant target = targets.getFirst();
            return new SkillResult(this, user, List.of(new Hit(target, target.takeDamage(100), HitOutcome.HIT)));
        }
    }

    static final class Payback implements ChargedSkill {

        @Override
        public String code() {
            return "PAYBACK";
        }

        @Override
        public String name() {
            return "Payback";
        }

        @Override
        public Targeting targeting() {
            return Targeting.SINGLE;
        }

        @Override
        public SkillResult windUp(Combatant user, int stage, RandomGenerator rng) {
            StatusEffect shield = StatusEffect.protectedBy(1, 50);
            user.afflict(shield);
            return new SkillResult(this, user, List.of(Hit.effect(user, shield)));
        }

        @Override
        public SkillResult release(Combatant user, List<Combatant> targets, Charge charge, RandomGenerator rng) {
            Combatant target = targets.getFirst();
            return new SkillResult(this, user,
                    List.of(new Hit(target, target.takeDamage(charge.stored()), HitOutcome.HIT)));
        }
    }

    private static Combatant hero() {
        return new Combatant("Cheems", CombatStats.basic(200, 10, 0)).fueledBy(ResourcePool.stamina(100, 10), 100);
    }

    private static Combatant doge(int attack) {
        return new Combatant("Doge", CombatStats.basic(1000, attack, 0));
    }

    private static Battle battle(Combatant player, Combatant enemy) {
        return new Battle(player, List.of(enemy), (foe, target, rng) -> BONK, ConstantRandom.NEUTRAL);
    }

    @Test
    void firstUseWindsUpAndTheSecondReleases() {
        Combatant cheems = hero();
        Combatant doge = doge(0);
        Battle battle = battle(cheems, doge);
        Skill smash = new Smash(1);

        RoundResult windUp = battle.act(smash, doge);

        assertThat(doge.getHp()).isEqualTo(1000);
        assertThat(cheems.getCharge()).contains(new Charge("SMASH", 1, 1));
        assertThat(cheems.getResource()).isEqualTo(100 - 30 + 10);
        assertThat(BattleNarrator.narrate(windUp)).contains("Cheems winds up Smash...");

        battle.act(smash, doge);

        assertThat(doge.getHp()).isEqualTo(900);
        assertThat(cheems.getCharge()).isEmpty();
        assertThat(cheems.getResource()).isEqualTo(90);
    }

    @Test
    void windUpCanExposeTheUser() {
        Combatant cheems = hero();
        Combatant doge = doge(20);

        battle(cheems, doge).act(new Smash(1), doge);

        assertThat(cheems.getHp()).isEqualTo(200 - 30);
        assertThat(cheems.has(StatusType.VULNERABLE)).isFalse();
    }

    @Test
    void longerChargesNeedMoreWindUps() {
        Combatant cheems = hero();
        Combatant doge = doge(0);
        Battle battle = battle(cheems, doge);
        Skill smash = new Smash(2);

        battle.act(smash, doge);
        battle.act(smash, doge);
        assertThat(doge.getHp()).isEqualTo(1000);
        assertThat(cheems.getCharge()).map(Charge::stage).contains(2);

        battle.act(smash, doge);
        assertThat(doge.getHp()).isEqualTo(900);
    }

    @Test
    void doingAnythingElseBreaksTheCharge() {
        Combatant cheems = hero();
        Combatant doge = doge(0);
        Battle battle = battle(cheems, doge);
        Skill smash = new Smash(1);

        battle.act(smash, doge);
        RoundResult distracted = battle.act(BONK, doge);

        assertThat(cheems.getCharge()).isEmpty();
        assertThat(distracted.actions()).contains(new ChargeBroken(cheems, "SMASH"));
        assertThat(BattleNarrator.narrate(distracted)).contains("Cheems loses focus. SMASH fizzles out.");

        battle.act(smash, doge);
        assertThat(cheems.getCharge()).map(Charge::stage).contains(1);
    }

    @Test
    void beingStunnedDoesNotBreakTheCharge() {
        Combatant cheems = hero();
        Combatant doge = doge(0);
        Battle battle = battle(cheems, doge);
        Skill smash = new Smash(1);

        battle.act(smash, doge);
        cheems.afflict(StatusEffect.stun(1));
        battle.act(smash, doge);

        assertThat(cheems.getCharge()).isPresent();
        battle.act(smash, doge);
        assertThat(cheems.getCharge()).isEmpty();
        assertThat(doge.getHp()).isEqualTo(900);
    }

    @Test
    void chargeStoresTheDamageTakenWhileWindingUp() {
        Combatant cheems = hero();
        Combatant doge = doge(40);
        Battle battle = battle(cheems, doge);
        Skill payback = new Payback();

        battle.act(payback, doge);

        assertThat(cheems.getHp()).isEqualTo(200 - 20);
        assertThat(cheems.getCharge()).map(Charge::stored).contains(20);

        battle.act(payback, doge);

        assertThat(doge.getHp()).isEqualTo(1000 - 20);
    }

    @Test
    void releaseIsFreeEvenWhenDrained() {
        Combatant cheems = new Combatant("Cheems", CombatStats.basic(200, 10, 0))
                .fueledBy(ResourcePool.stamina(100, 0), 30);
        Combatant doge = doge(0);
        Battle battle = battle(cheems, doge);
        Skill smash = new Smash(1);

        battle.act(smash, doge);
        assertThat(cheems.getResource()).isZero();
        assertThat(smash.costFor(cheems)).isZero();

        battle.act(smash, doge);
        assertThat(doge.getHp()).isEqualTo(900);
        assertThatThrownBy(() -> battle.act(smash, doge)).isInstanceOf(IllegalStateException.class);
    }
}
