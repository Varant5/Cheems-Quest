package com.cheemsquest.domain;

import com.cheemsquest.engine.attribute.Resistances;
import com.cheemsquest.engine.combat.BattleStatus;
import com.cheemsquest.engine.model.Charge;
import com.cheemsquest.engine.model.ResourcePool;
import com.cheemsquest.engine.model.ResourceType;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.skill.ChargedSkill;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.Targeting;
import com.cheemsquest.engine.skill.SkillType;
import com.cheemsquest.persistence.Encounter;
import com.cheemsquest.persistence.EncounterEnemy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public record EncounterView(UUID id, BattleStatus status, List<EnemyView> enemies, boolean lucky,
                            List<StatusView> playerStatuses, ResourceView resource, ChargeView charge) {

    public record ChargeView(String skill, int stage, int turns, boolean ready) {

        static ChargeView of(Charge charge) {
            int turns = SkillType.valueOf(charge.skill()).skill() instanceof ChargedSkill charged
                    ? charged.chargeTurns()
                    : 1;
            return new ChargeView(charge.skill(), charge.stage(), turns, charge.stage() >= turns);
        }
    }

    public record ResourceView(ResourceType type, int current, int max) {
    }

    public record EnemyView(int position, String code, String name, int hp, int maxHp, int phase,
                            List<StatusView> statuses, Resistances resistances, IntentView intent) {
    }

    public enum IntentKind {
        ATTACK, AFFLICT, BOOST, SUMMON
    }

    public record IntentView(String skill, String name, IntentKind kind, StatusType status) {

        static IntentView of(String code) {
            return SkillType.find(code).map(type -> {
                Skill skill = type.skill();
                IntentKind kind = skill.summons().isPresent() ? IntentKind.SUMMON
                        : skill.targeting() == Targeting.SELF ? IntentKind.BOOST
                        : skill.inflicts().isPresent() ? IntentKind.AFFLICT
                        : IntentKind.ATTACK;
                return new IntentView(code, skill.name(), kind, skill.inflicts().orElse(null));
            }).orElse(null);
        }
    }

    public record StatusView(StatusType type, int turns, int power) {

        static List<StatusView> of(List<StatusEffect> effects) {
            return effects.stream().map(effect -> new StatusView(effect.type(), effect.turns(), effect.power())).toList();
        }
    }

    static List<String> enemyLabels(Encounter encounter) {
        return labels(encounter.getEnemies().stream().map(e -> e.getEnemy().getName()).toList());
    }

    static List<String> labels(List<String> names) {
        Map<String, Long> counts = names.stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        Map<String, Integer> seen = new HashMap<>();
        return names.stream()
                .map(name -> counts.get(name) == 1
                        ? name
                        : name + " " + (char) ('A' + seen.merge(name, 1, Integer::sum) - 1))
                .toList();
    }

    static EncounterView from(Encounter encounter) {
        List<EncounterEnemy> enemies = encounter.getEnemies();
        List<String> labels = enemyLabels(encounter);
        ResourcePool pool = encounter.getCharacter().getCharacterClass().resourcePool();
        List<EnemyView> views = IntStream.range(0, enemies.size())
                .mapToObj(i -> {
                    EncounterEnemy e = enemies.get(i);
                    int maxHp = encounter.enemyStats(i).maxHp();
                    return new EnemyView(i, e.getEnemy().getCode(), labels.get(i),
                            e.getCurrentHp(), maxHp, e.getEnemy().phaseAt(e.getCurrentHp(), maxHp),
                            StatusView.of(encounter.statusesOf(i)), encounter.enemyStats(i).resistances(),
                            e.getCurrentHp() > 0 ? IntentView.of(e.getIntentSkill()) : null);
                })
                .toList();
        return new EncounterView(encounter.getId(), encounter.getStatus(), views, encounter.isPlayerLucky(),
                StatusView.of(encounter.statusesOf(Encounter.PLAYER)),
                new ResourceView(pool.type(), encounter.getPlayerResource(), pool.max()),
                encounter.playerCharge().map(ChargeView::of).orElse(null));
    }

    String enemyNames() {
        return enemies.stream().map(EnemyView::name).collect(Collectors.joining(" and "));
    }

    String introduction() {
        return enemyNames() + (enemies.size() == 1 ? " blocks" : " block") + " the path!";
    }
}
