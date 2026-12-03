package com.cheemsquest.domain;

import com.cheemsquest.engine.skilltree.Passive;
import com.cheemsquest.engine.skilltree.PassiveEffect;
import com.cheemsquest.persistence.DungeonRun;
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
            int bonus = goldBonus(character, amount);
            character.addGold(amount + bonus);
            log.add(character.getName() + " finds " + (amount + bonus) + " gold" + bonusNote(bonus) + ".");
        }
    }

    static void stashGold(GameCharacter character, DungeonRun run, int amount, GameLog log) {
        if (amount > 0) {
            int bonus = goldBonus(character, amount);
            run.stashGold(amount + bonus);
            log.add((amount + bonus) + " gold" + bonusNote(bonus) + " goes into the bag.");
        }
    }

    private static int goldBonus(GameCharacter character, int amount) {
        return Passive.percentOf(amount, character.percentBonus(PassiveEffect.GOLD_PERCENT));
    }

    private static String bonusNote(int bonus) {
        return bonus > 0 ? " (+" + bonus + " talent bonus)" : "";
    }
}
