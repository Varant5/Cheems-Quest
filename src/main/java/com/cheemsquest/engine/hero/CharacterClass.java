package com.cheemsquest.engine.hero;

import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.ScalingProfile;
import com.cheemsquest.engine.skilltree.SkillTree;

public enum CharacterClass {
    WARRIOR("Bonk Knight", ScalingProfile.WARRIOR, SkillTree.WARRIOR,
            "Sturdy and simple. Strength hits hard and props up defense, vitality keeps the bonks coming."),
    MAGE("Such Wizard", ScalingProfile.MAGE, SkillTree.MAGE,
            "Fragile but much smart. Intelligence fuels magic that ignores armor and shields against spells."),
    ROGUE("Sneaky Doge", ScalingProfile.ROGUE, SkillTree.ROGUE,
            "Quick paws. Agility adds attack and dodges, crits and combos do the rest.");

    private final String displayName;
    private final ScalingProfile profile;
    private final SkillTree skillTree;
    private final String description;

    CharacterClass(String displayName, ScalingProfile profile, SkillTree skillTree, String description) {
        this.displayName = displayName;
        this.profile = profile;
        this.skillTree = skillTree;
        this.description = description;
    }

    public String displayName() {
        return displayName;
    }

    public ScalingProfile profile() {
        return profile;
    }

    public SkillTree skillTree() {
        return skillTree;
    }

    public String description() {
        return description;
    }

    public Attribute mainAttribute() {
        return profile.mainAttribute();
    }
}
