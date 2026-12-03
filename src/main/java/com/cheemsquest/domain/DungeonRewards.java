package com.cheemsquest.domain;

import com.cheemsquest.persistence.Dungeon;
import com.cheemsquest.persistence.DungeonRun;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.Item;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class DungeonRewards {

    private final ItemRewards itemRewards;

    void emptyBag(DungeonRun run, GameLog log) {
        GameCharacter character = run.getCharacter();
        if (run.isBagEmpty()) {
            log.add("The bag is empty. Such light.");
            return;
        }
        log.add(character.getName() + " empties the bag.");
        if (run.getBagGold() > 0) {
            character.addGold(run.getBagGold());
            log.add("+" + run.getBagGold() + " gold.");
        }
        for (Item item : run.getBag()) {
            itemRewards.grant(character, item, "+" + item.getName() + " (" + item.getRarity() + ").", log);
        }
    }

    void loseBag(DungeonRun run, GameLog log) {
        if (!run.isBagEmpty()) {
            int items = run.getBag().size();
            log.add("The bag (" + run.getBagGold() + " gold, " + items + (items == 1 ? " item" : " items")
                    + ") stays in the tunnels. Much sad.");
        }
    }

    void clearReward(DungeonRun run, GameLog log) {
        GameCharacter character = run.getCharacter();
        Dungeon dungeon = run.getDungeon();
        if (dungeon.getClearExp() > 0) {
            Rewards.grantExperience(character, dungeon.getClearExp(), log);
        }
        dungeon.clearItem().ifPresent(item -> itemRewards.grant(character, item,
                "Hoard prize: " + item.getName() + " (" + item.getRarity() + ")!", log));
    }
}
