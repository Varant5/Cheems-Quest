package com.cheemsquest.domain;

import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.item.GearRequirement;
import com.cheemsquest.engine.model.ResourceType;
import com.cheemsquest.engine.skill.SkillType;
import com.cheemsquest.engine.skilltree.Passive;
import com.cheemsquest.engine.skilltree.PassiveEffect;
import com.cheemsquest.engine.skilltree.SkillTree;
import com.cheemsquest.engine.skilltree.Talent;
import com.cheemsquest.engine.skilltree.TalentState;
import com.cheemsquest.engine.skilltree.TreeSpot;
import com.cheemsquest.persistence.GameCharacter;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record SkillTreeView(
        CharacterClass characterClass,
        ResourceType resource,
        int level,
        int skillPoints,
        int resetCost,
        boolean resetHere,
        List<TalentView> talents) {

    public record TalentView(
            Talent code,
            String name,
            boolean active,
            String hint,
            String detail,
            Integer cost,
            GearRequirement requires,
            int rank,
            int maxRank,
            PassiveEffect effect,
            Integer amount,
            TalentState state,
            Integer column,
            Integer row,
            List<Talent> links) {

        static TalentView of(SkillTree tree, Talent talent, Set<Talent> learned, Map<Talent, Integer> ranks) {
            Passive passive = talent.passive().orElse(null);
            TreeSpot spot = tree.spot(talent).orElse(null);
            return new TalentView(talent, talent.displayName(), talent.isActive(),
                    talent.hint().orElse(null),
                    talent.detail().orElse(null),
                    talent.isActive() ? SkillType.valueOf(talent.name()).skill().cost() : null,
                    talent.isActive() ? SkillType.valueOf(talent.name()).skill().requires().orElse(null) : null,
                    tree.rank(talent, learned, ranks),
                    talent.maxRank(),
                    passive == null ? null : passive.effect(),
                    passive == null ? null : passive.amount(),
                    tree.state(talent, learned),
                    spot == null ? null : spot.column(),
                    spot == null ? null : spot.row(),
                    List.copyOf(tree.neighbours(talent)));
        }
    }

    static int resetCost(GameCharacter character) {
        return character.spentSkillPoints() * GameRules.RESPEC_COST_PER_POINT;
    }

    static SkillTreeView from(GameCharacter character) {
        SkillTree tree = character.skillTree();
        Set<Talent> learned = character.learnedTalents();
        Map<Talent, Integer> ranks = character.talentRanks();
        List<TalentView> talents = tree.talents().stream()
                .map(talent -> TalentView.of(tree, talent, learned, ranks))
                .toList();
        boolean atHome = GameRules.HOME_LOCATION.equals(character.getLocation().getCode());
        return new SkillTreeView(character.getCharacterClass(),
                character.getCharacterClass().resourcePool().type(), character.getLevel(), character.skillPoints(),
                resetCost(character), atHome, talents);
    }
}
