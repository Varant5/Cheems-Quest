package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.model.BattleEvent;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.Perk;
import com.cheemsquest.engine.model.Reflection;
import com.cheemsquest.engine.model.ReactionSplash;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.model.Summon;
import com.cheemsquest.engine.skill.Hit;
import com.cheemsquest.engine.skill.Reaction;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.SkillResult;
import com.cheemsquest.engine.skill.SkillType;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class Battle {

    private final Combatant player;
    private final List<Combatant> enemies;
    private final EnemyAi enemyAi;
    private final RandomGenerator rng;
    private final Summoner summoner;
    private final List<BattleEvent> log = new ArrayList<>();
    private boolean summonUsed;
    private final Map<Combatant, Integer> hpAtRoundStart = new IdentityHashMap<>();
    private BattleState state = new PlayerTurn();

    public Battle(Combatant player, List<Combatant> enemies, EnemyAi enemyAi, RandomGenerator rng) {
        this(player, enemies, enemyAi, rng, Summoner.NONE, false);
    }

    public Battle(Combatant player, List<Combatant> enemies, EnemyAi enemyAi, RandomGenerator rng,
                  Summoner summoner, boolean summonUsed) {
        this.player = Objects.requireNonNull(player, "player");
        this.enemies = new ArrayList<>(enemies);
        this.enemyAi = Objects.requireNonNull(enemyAi, "enemyAi");
        this.rng = Objects.requireNonNull(rng, "rng");
        this.summoner = Objects.requireNonNull(summoner, "summoner");
        this.summonUsed = summonUsed;
        if (!player.isAlive()) {
            throw new IllegalArgumentException("player must be alive to start a battle");
        }
        if (livingEnemies().isEmpty()) {
            throw new IllegalArgumentException("battle needs at least one living enemy");
        }
    }

    public RoundResult act(Skill skill, Combatant target) {
        Objects.requireNonNull(skill, "skill");
        int logSizeBefore = log.size();
        hpAtRoundStart.clear();
        enemies.forEach(enemy -> hpAtRoundStart.put(enemy, enemy.getHp()));

        state = state.onPlayerAction(this, skill, target);
        while (state.status() == BattleStatus.ENEMY_TURN) {
            state = state.advance(this);
        }

        return new RoundResult(log.subList(logSizeBefore, log.size()), state.status());
    }

    /**
     * Convenience overload: AoE skills hit everyone, single-target skills
     * pick the only living enemy (fails if there is more than one).
     */
    public RoundResult act(Skill skill) {
        List<Combatant> living = livingEnemies();
        Combatant target = living.size() == 1 ? living.getFirst() : null;
        return act(skill, target);
    }

    public BattleStatus getStatus() {
        return state.status();
    }

    public Combatant getPlayer() {
        return player;
    }

    public List<Combatant> getEnemies() {
        return List.copyOf(enemies);
    }

    public boolean isSummonUsed() {
        return summonUsed;
    }

    public List<BattleEvent> getLog() {
        return List.copyOf(log);
    }

    List<Combatant> livingEnemies() {
        return enemies.stream().filter(Combatant::isAlive).toList();
    }

    List<Combatant> resolveTargets(Skill skill, Combatant target) {
        return switch (skill.targeting()) {
            case ALL_ENEMIES -> livingEnemies();
            case SELF -> List.of(player);
            case SINGLE -> List.of(requireTarget(skill, target));
            case CHAIN -> {
                List<Combatant> chain = new ArrayList<>(List.of(requireTarget(skill, target)));
                livingEnemies().stream().filter(enemy -> enemy != target).forEach(chain::add);
                yield chain;
            }
        };
    }

    private Combatant requireTarget(Skill skill, Combatant target) {
        if (target == null) {
            throw new IllegalArgumentException(skill.name() + " needs a target");
        }
        if (!enemies.contains(target)) {
            throw new IllegalArgumentException(target.getName() + " is not an enemy in this battle");
        }
        if (!target.isAlive()) {
            throw new IllegalArgumentException(target.getName() + " is already defeated");
        }
        return target;
    }

    boolean usable(Combatant enemy, Skill skill) {
        return enemy.isReady(skill.code()) && (skill.summons().isEmpty() || !summonUsed);
    }

    public void planIntents() {
        for (Combatant enemy : livingEnemies()) {
            if (enemy.has(StatusType.STUN)) {
                enemy.planIntent(null);
                continue;
            }
            Skill skill = enemyAi.plan(enemy, player, candidate -> plannable(enemy, candidate), rng);
            enemy.planIntent(plannable(enemy, skill) ? skill.code() : null);
        }
    }

    Optional<Skill> plannedSkill(Combatant enemy) {
        return enemy.getIntent()
                .flatMap(code -> SkillType.find(code).map(SkillType::skill))
                .filter(skill -> usable(enemy, skill));
    }

    private boolean plannable(Combatant enemy, Skill skill) {
        return enemy.isReadyNextTurn(skill.code()) && (skill.summons().isEmpty() || !summonUsed);
    }

    void summon(Combatant caller, Skill skill) {
        if (summonUsed) {
            throw new IllegalStateException("Only one summon per battle");
        }
        Combatant summoned = summoner.summon(skill.summons().orElseThrow());
        summonUsed = true;
        enemies.add(summoned);
        summoned.afflict(StatusEffect.stun(1));
        record(new Summon(caller, summoned, skill.code()));
    }

    void perform(Combatant user, Skill skill, List<Combatant> targets) {
        SkillResult result = skill.use(user, targets, rng);
        record(result);
        for (Hit hit : result.hits()) {
            if (hit.reaction() == Reaction.SHOCK) {
                shock(user, hit.target());
            } else if (hit.reaction() == Reaction.OVERLOAD) {
                overload(user, hit);
            }
        }
        for (Hit hit : result.hits()) {
            if (hit.target() != user && hit.outcome().dealsDamage()) {
                hit.target().absorbIntoCharge(hit.damage());
            }
            int percent = hit.target().power(StatusType.REFLECT);
            if (percent == 0 || hit.target() == user || !hit.outcome().dealsDamage() || !user.isAlive()) {
                continue;
            }
            int reflected = hit.damage() * percent / 100;
            if (reflected > 0) {
                record(new Reflection(hit.target(), user, user.takeDamage(reflected)));
            }
        }
    }

    private List<Combatant> sideOf(Combatant struck) {
        return struck == player ? List.of(player) : livingEnemies();
    }

    private void shock(Combatant source, Combatant struck) {
        for (Combatant soaked : sideOf(struck)) {
            if (soaked.isAlive() && (soaked == struck || soaked.has(StatusType.WET))) {
                soaked.cure(StatusType.WET);
                int damage = soaked.takeDamage(Reaction.shockDamage(soaked, source.perk(Perk.REACTION_BOOST)));
                record(new ReactionSplash(source, soaked, damage, Reaction.SHOCK.name()));
            }
        }
    }

    private void overload(Combatant source, Hit hit) {
        int splash = Reaction.overloadSplash(hit.damage());
        for (Combatant bystander : sideOf(hit.target())) {
            if (bystander != hit.target() && bystander.isAlive()) {
                int damage = bystander.takeDamage(splash);
                record(new ReactionSplash(source, bystander, damage, Reaction.OVERLOAD.name()));
            }
        }
    }

    void record(BattleEvent event) {
        log.add(event);
    }

    int hpAtRoundStart(Combatant enemy) {
        return hpAtRoundStart.getOrDefault(enemy, enemy.getHp());
    }

    EnemyAi enemyAi() {
        return enemyAi;
    }

    RandomGenerator rng() {
        return rng;
    }
}
