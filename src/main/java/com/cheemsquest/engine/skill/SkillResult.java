package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.model.BattleEvent;
import com.cheemsquest.engine.model.Combatant;

import java.util.List;

public record SkillResult(String skill, String skillName, Combatant user, List<Hit> hits, int gold, boolean charging)
        implements BattleEvent {

    public SkillResult {
        hits = List.copyOf(hits);
        if (gold < 0) {
            throw new IllegalArgumentException("gold cannot be negative, got " + gold);
        }
    }

    public SkillResult(String skill, String skillName, Combatant user, List<Hit> hits, int gold) {
        this(skill, skillName, user, hits, gold, false);
    }

    public SkillResult(String skill, String skillName, Combatant user, List<Hit> hits) {
        this(skill, skillName, user, hits, 0);
    }

    public SkillResult(Skill skill, Combatant user, List<Hit> hits, int gold) {
        this(skill.code(), skill.name(), user, hits, gold);
    }

    public SkillResult(Skill skill, Combatant user, List<Hit> hits) {
        this(skill, user, hits, 0);
    }

    @Override
    public Combatant actor() {
        return user;
    }

    public int totalDamage() {
        return hits.stream().filter(hit -> hit.outcome().dealsDamage()).mapToInt(Hit::damage).sum();
    }
}
