package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.model.ChargeBroken;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.ExtraAction;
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
        if (!player.canAfford(skill.costFor(player))) {
            throw new IllegalStateException(player.getName() + " is too tired for " + skill.name());
        }

        boolean bonus = player.has(StatusType.BONUS_ACTION);
        boolean blind = player.has(StatusType.BLIND) && skill.targeting() != Targeting.SELF;
        List<StatusTick> ticks = List.of();
        if (bonus) {
            player.cure(StatusType.BONUS_ACTION);
        } else {
            ticks = player.startTurn(battle.rng());
            ticks.forEach(battle::record);
        }
        if (!player.isAlive()) {
            return new Defeat();
        }
        boolean acting = ticks.stream().noneMatch(StatusTick::skipsTurn);
        boolean hasted = !bonus && acting && player.has(StatusType.HASTE);
        if (acting) {
            player.spend(skill.costFor(player));
            player.getCharge()
                    .filter(charge -> !charge.skill().equals(skill.code()))
                    .ifPresent(charge -> {
                        player.dropCharge();
                        battle.record(new ChargeBroken(player, charge.skill()));
                    });
            if (blind) {
                player.cure(StatusType.BLIND);
                StatusEffect shades = StatusEffect.shades(SHADES_TURNS);
                player.afflict(shades);
                List<Hit> hits = new ArrayList<>(targets.stream().map(Hit::blinded).toList());
                hits.add(Hit.effect(player, shades));
                battle.record(new SkillResult(skill, player, hits));
            } else {
                battle.perform(player, skill, targets);
            }
        }
        if (!player.isAlive()) {
            return new Defeat();
        }
        if (battle.livingEnemies().isEmpty()) {
            return new Victory();
        }
        if (bonus) {
            return new EnemyTurn();
        }
        player.regenerate();
        if (hasted) {
            player.consumeOne(StatusType.HASTE);
            player.afflict(StatusEffect.bonusAction());
            battle.record(new ExtraAction(player));
            return new PlayerTurn();
        }
        return new EnemyTurn();
    }
}
