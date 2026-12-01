package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.BattleEvent;
import com.cheemsquest.engine.model.Combatant;

import java.util.List;

public record SkillResult(String skillName, Combatant user, List<Hit> hits, int gold) implements BattleEvent {

    public SkillResult {
        hits = List.copyOf(hits);
        if (gold < 0) {
            throw new IllegalArgumentException("gold cannot be negative, got " + gold);
        }
    }

    public SkillResult(String skillName, Combatant user, List<Hit> hits) {
        this(skillName, user, hits, 0);
    }

    @Override
    public Combatant actor() {
        return user;
    }

    public int totalDamage() {
        return hits.stream().filter(hit -> hit.outcome().dealsDamage()).mapToInt(Hit::damage).sum();
    }
}
