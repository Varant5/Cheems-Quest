package com.cheemsquest.engine.item;

import com.cheemsquest.engine.model.ResourceType;
import com.cheemsquest.engine.skill.Skill;

import java.util.Optional;

public enum ItemEffect {
    HEAL,
    PERMANENT_MAIN_ATTRIBUTE,
    GUARANTEED_CRIT,
    RESTORE_MANA,
    RESTORE_STAMINA;

    public Optional<Skill> inBattle(String itemCode, String itemName, int power) {
        return switch (this) {
            case HEAL -> Optional.of(new HealingItem(itemCode, itemName, power));
            case GUARANTEED_CRIT -> Optional.of(new LuckyCharm(itemCode, itemName));
            case RESTORE_MANA, RESTORE_STAMINA -> Optional.of(new ResourcePotion(itemCode, itemName, power));
            case PERMANENT_MAIN_ATTRIBUTE -> Optional.empty();
        };
    }

    public Optional<ResourceType> restoredResource() {
        return switch (this) {
            case RESTORE_MANA -> Optional.of(ResourceType.MANA);
            case RESTORE_STAMINA -> Optional.of(ResourceType.STAMINA);
            case HEAL, PERMANENT_MAIN_ATTRIBUTE, GUARANTEED_CRIT -> Optional.empty();
        };
    }
}
