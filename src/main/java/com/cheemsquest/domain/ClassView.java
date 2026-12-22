package com.cheemsquest.domain;

import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatBonus;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.ScalingProfile;
import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.model.ResourceType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record ClassView(
        CharacterClass code,
        String name,
        String description,
        Attribute mainAttribute,
        Attributes startingAttributes,
        CombatStats startingStats,
        Map<Attribute, String> attributeEffects,
        ResourceType resource) {

    static ClassView of(CharacterClass characterClass) {
        ScalingProfile profile = characterClass.profile();
        return new ClassView(characterClass, characterClass.displayName(), characterClass.description(),
                profile.mainAttribute(), profile.startingAttributes(),
                profile.combatStats(profile.startingAttributes(), CombatBonus.NONE), effects(profile),
                characterClass.resourcePool().type());
    }

    static Map<Attribute, String> effects(ScalingProfile profile) {
        Map<Attribute, String> effects = new EnumMap<>(Attribute.class);
        effects.put(Attribute.STRENGTH, join(perPoint(profile.physicalPerStrength(), "ATK"),
                "+1 DEF per " + ScalingProfile.DEFENSE_DIVISOR));
        effects.put(Attribute.AGILITY, join(perPoint(profile.physicalPerAgility(), "ATK"),
                "+1% dodge each (max " + ScalingProfile.DODGE_CAP + "%)"));
        effects.put(Attribute.INTELLIGENCE, join(perPoint(profile.magicPerIntelligence(), "MATK"),
                "+1 MDEF per " + ScalingProfile.DEFENSE_DIVISOR));
        effects.put(Attribute.VITALITY, perPoint(profile.hpPerVitality(), "max HP"));
        effects.put(Attribute.LUCK, "+1% crit each, +1% gold & loot per " + ScalingProfile.LUCK_PER_REWARD_PERCENT);
        return effects;
    }

    private static String perPoint(int amount, String stat) {
        return amount > 0 ? "+" + amount + " " + stat + " each" : "";
    }

    private static String join(String... parts) {
        List<String> present = new ArrayList<>();
        for (String part : parts) {
            if (!part.isEmpty()) {
                present.add(part);
            }
        }
        return String.join(", ", present);
    }
}
