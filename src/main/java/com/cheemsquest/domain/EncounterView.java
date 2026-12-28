package com.cheemsquest.domain;

import com.cheemsquest.engine.attribute.Resistances;
import com.cheemsquest.engine.combat.BattleStatus;
import com.cheemsquest.engine.model.Charge;
import com.cheemsquest.engine.model.ResourcePool;
import com.cheemsquest.engine.model.ResourceType;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.skill.ChargedSkill;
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
                            List<StatusView> statuses, Resistances resistances) {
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
                            StatusView.of(encounter.statusesOf(i)), encounter.enemyStats(i).resistances());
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
