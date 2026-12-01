package com.cheemsquest.domain;

import com.cheemsquest.engine.skilltree.Passive;
import com.cheemsquest.engine.skilltree.PassiveEffect;
import com.cheemsquest.persistence.GameCharacter;

final class Rewards {

    private Rewards() {
    }

    static void grantExperience(GameCharacter character, int amount, GameLog log) {
        int bonus = Passive.percentOf(amount, character.percentBonus(PassiveEffect.EXPERIENCE_PERCENT));
        int levelsGained = character.gainExperience(amount + bonus);
        log.add(character.getName() + " gains " + (amount + bonus) + " EXP" + bonusNote(bonus) + ".");
        if (levelsGained > 0) {
            log.add("LEVEL UP! " + character.getName() + " is now level " + character.getLevel() + ". Much stronger!");
        }
    }

    static void grantGold(GameCharacter character, int amount, GameLog log) {
        if (amount > 0) {
            int bonus = Passive.percentOf(amount, character.percentBonus(PassiveEffect.GOLD_PERCENT));
            character.addGold(amount + bonus);
            log.add(character.getName() + " finds " + (amount + bonus) + " gold" + bonusNote(bonus) + ".");
        }
    }

    private static String bonusNote(int bonus) {
        return bonus > 0 ? " (+" + bonus + " talent bonus)" : "";
    }
}
