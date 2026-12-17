package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusTick;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.skill.Hit;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.SkillResult;
import com.cheemsquest.engine.skill.Targeting;

import java.util.ArrayList;
import java.util.List;

record PlayerTurn() implements BattleState {

    static final int SHADES_TURNS = 2;

    @Override
    public BattleStatus status() {
        return BattleStatus.PLAYER_TURN;
    }

    @Override
    public BattleState onPlayerAction(Battle battle, Skill skill, Combatant target) {
        List<Combatant> targets = battle.resolveTargets(skill, target);
        Combatant player = battle.getPlayer();
        skill.blockedBy().filter(player::has).ifPresent(status -> {
            throw new IllegalStateException(player.getName() + " cannot use " + skill.name() + " while " + status);
        });
        if (!player.canAfford(skill.cost())) {
            throw new IllegalStateException(player.getName() + " is too tired for " + skill.name());
        }

        boolean blind = player.has(StatusType.BLIND) && skill.targeting() != Targeting.SELF;
        List<StatusTick> ticks = player.startTurn();
        ticks.forEach(battle::record);
        if (!player.isAlive()) {
            return new Defeat();
        }
        if (ticks.stream().noneMatch(StatusTick::skipsTurn)) {
            player.spend(skill.cost());
            if (blind) {
                player.cure(StatusType.BLIND);
                StatusEffect shades = StatusEffect.shades(SHADES_TURNS);
                player.afflict(shades);
                List<Hit> hits = new ArrayList<>(targets.stream().map(Hit::blinded).toList());
                hits.add(Hit.effect(player, shades));
                battle.record(new SkillResult(skill, player, hits));
            } else {
                battle.record(skill.use(player, targets, battle.rng()));
            }
        }
        player.regenerate();
        return battle.livingEnemies().isEmpty() ? new Victory() : new EnemyTurn();
    }
}
