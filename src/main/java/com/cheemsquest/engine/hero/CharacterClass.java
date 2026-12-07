package com.cheemsquest.engine.hero;

import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.ScalingProfile;

public enum CharacterClass {
    WARRIOR("Bonk Knight", ScalingProfile.WARRIOR,
            "Sturdy and simple. Strength hits hard and props up defense, vitality keeps the bonks coming."),
    MAGE("Such Wizard", ScalingProfile.MAGE,
            "Fragile but much smart. Intelligence fuels magic that ignores armor and shields against spells."),
    ROGUE("Sneaky Doge", ScalingProfile.ROGUE,
            "Quick paws. Agility adds attack and dodges, crits and combos do the rest.");

    private final String displayName;
    private final ScalingProfile profile;
    private final String description;

    CharacterClass(String displayName, ScalingProfile profile, String description) {
        this.displayName = displayName;
        this.profile = profile;
        this.description = description;
    }

    public String displayName() {
        return displayName;
    }

    public ScalingProfile profile() {
        return profile;
    }

    public String description() {
        return description;
    }

    public Attribute mainAttribute() {
        return profile.mainAttribute();
    }
}
