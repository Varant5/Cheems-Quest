package com.cheemsquest.engine.item;

import com.cheemsquest.engine.skill.Skill;

import java.util.Optional;

public enum ItemEffect {
    HEAL,
    PERMANENT_MAIN_ATTRIBUTE,
    GUARANTEED_CRIT;

    public Optional<Skill> inBattle(String itemCode, String itemName, int power) {
        return switch (this) {
            case HEAL -> Optional.of(new HealingItem(itemCode, itemName, power));
            case GUARANTEED_CRIT -> Optional.of(new LuckyCharm(itemCode, itemName));
            case PERMANENT_MAIN_ATTRIBUTE -> Optional.empty();
        };
    }
}
