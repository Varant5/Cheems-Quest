package com.cheemsquest.domain;

import com.cheemsquest.engine.skilltree.Passive;
import com.cheemsquest.engine.skilltree.PassiveEffect;
import com.cheemsquest.engine.skilltree.SkillTree;
import com.cheemsquest.engine.skilltree.Talent;
import com.cheemsquest.engine.skilltree.TalentState;
import com.cheemsquest.persistence.GameCharacter;

import java.util.List;
import java.util.Set;

public record SkillTreeView(int level, int skillPoints, List<TalentView> talents) {

    public record TalentView(
            Talent code,
            String name,
            boolean active,
            PassiveEffect effect,
            Integer amount,
            TalentState state,
            List<Talent> links) {

        static TalentView of(SkillTree tree, Talent talent, Set<Talent> learned) {
            Passive passive = talent.passive().orElse(null);
            return new TalentView(talent, talent.displayName(), talent.isActive(),
                    passive == null ? null : passive.effect(),
                    passive == null ? null : passive.amount(),
                    tree.state(talent, learned),
                    List.copyOf(tree.neighbours(talent)));
        }
    }

    static SkillTreeView from(GameCharacter character) {
        SkillTree tree = SkillTree.CHEEMS;
        Set<Talent> learned = character.learnedTalents();
        List<TalentView> talents = tree.talents().stream()
                .map(talent -> TalentView.of(tree, talent, learned))
                .toList();
        return new SkillTreeView(character.getLevel(), character.skillPoints(), talents);
    }
}
