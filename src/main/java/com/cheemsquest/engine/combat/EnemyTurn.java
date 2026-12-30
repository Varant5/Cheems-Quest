package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.ExtraAction;
import com.cheemsquest.engine.model.PhaseShift;
import com.cheemsquest.engine.model.StatusTick;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.skill.Hit;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.SkillResult;
import com.cheemsquest.engine.skill.Targeting;

import java.util.List;

record EnemyTurn() implements BattleState {

    @Override
    public BattleStatus status() {
        return BattleStatus.ENEMY_TURN;
    }

    @Override
    public BattleState advance(Battle battle) {
        Combatant player = battle.getPlayer();
        for (Combatant enemy : battle.livingEnemies()) {
            List<StatusTick> ticks = enemy.startTurn(battle.rng());
            ticks.forEach(battle::record);
            if (!enemy.isAlive()) {
                continue;
            }
            boolean shifted = battle.enemyAi().phaseShift(enemy, battle.hpAtRoundStart(enemy))
                    .map(announcement -> {
                        battle.record(new PhaseShift(enemy, announcement));
                        return true;
                    })
                    .orElse(false);
            if (ticks.stream().anyMatch(StatusTick::skipsTurn)) {
                continue;
            }
            Skill planned = shifted ? null : battle.plannedSkill(enemy).orElse(null);
            Skill skill = takeAction(battle, enemy, player, planned);
            if (player.isAlive() && enemy.isAlive() && skill.extraAction()) {
                battle.record(new ExtraAction(enemy));
                takeAction(battle, enemy, player, null);
            }
            if (!player.isAlive()) {
                return new Defeat();
            }
        }
        if (battle.livingEnemies().isEmpty()) {
            return new Victory();
        }
        battle.planIntents();
        return new PlayerTurn();
    }

    private static Skill takeAction(Battle battle, Combatant enemy, Combatant player, Skill planned) {
        enemy.planIntent(null);
        Skill skill = planned != null ? planned
                : battle.enemyAi().chooseSkill(enemy, player, candidate -> battle.usable(enemy, candidate), battle.rng());
        if (!battle.usable(enemy, skill)) {
            throw new IllegalStateException(enemy.getName() + " cannot use " + skill.name() + " right now");
        }
        List<Combatant> targets = skill.targeting() == Targeting.SELF ? List.of(enemy) : List.of(player);
        if (enemy.has(StatusType.BLIND) && skill.targeting() != Targeting.SELF) {
            enemy.cure(StatusType.BLIND);
            battle.record(new SkillResult(skill, enemy, targets.stream().map(Hit::blinded).toList()));
        } else {
            battle.perform(enemy, skill, targets);
        }
        if (skill.cooldown() > 0) {
            enemy.startCooldown(skill.code(), skill.cooldown());
        }
        if (skill.summons().isPresent()) {
            battle.summon(enemy, skill);
        }
        return skill;
    }
}
