package com.cheemsquest.domain;

import com.cheemsquest.engine.skilltree.Passive;
import com.cheemsquest.engine.skilltree.PassiveEffect;
import com.cheemsquest.persistence.DungeonRun;
import com.cheemsquest.persistence.GameCharacter;

import java.util.ArrayList;
import java.util.List;

final class Rewards {

    private Rewards() {
    }

    static void grantExperience(GameCharacter character, int amount, GameLog log) {
        int bonus = Passive.percentOf(amount, character.percentBonus(PassiveEffect.EXPERIENCE_PERCENT));
        int levelsGained = character.gainExperience(amount + bonus);
        log.add(character.getName() + " gains " + (amount + bonus) + " EXP" + bonusNote(bonus, 0) + ".");
        if (levelsGained > 0) {
            log.add("LEVEL UP! " + character.getName() + " is now level " + character.getLevel() + ". Much stronger!");
        }
    }

    static void grantGold(GameCharacter character, int amount, GameLog log) {
        if (amount > 0) {
            int talent = talentGold(character, amount);
            int luck = luckGold(character, amount);
            character.addGold(amount + talent + luck);
            log.add(character.getName() + " finds " + (amount + talent + luck) + " gold" + bonusNote(talent, luck) + ".");
        }
    }

    static void stashGold(GameCharacter character, DungeonRun run, int amount, GameLog log) {
        if (amount > 0) {
            int talent = talentGold(character, amount);
            int luck = luckGold(character, amount);
            run.stashGold(amount + talent + luck);
            log.add((amount + talent + luck) + " gold" + bonusNote(talent, luck) + " goes into the bag.");
        }
    }

    private static int talentGold(GameCharacter character, int amount) {
        return Passive.percentOf(amount, character.percentBonus(PassiveEffect.GOLD_PERCENT));
    }

    private static int luckGold(GameCharacter character, int amount) {
        return amount * character.luckRewardPercent() / 100;
    }

    private static String bonusNote(int talent, int luck) {
        List<String> parts = new ArrayList<>();
        if (talent > 0) {
            parts.add("+" + talent + " talent bonus");
        }
        if (luck > 0) {
            parts.add("+" + luck + " luck");
        }
        return parts.isEmpty() ? "" : " (" + String.join(", ", parts) + ")";
    }
}
