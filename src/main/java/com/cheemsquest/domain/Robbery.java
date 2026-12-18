package com.cheemsquest.domain;

import com.cheemsquest.engine.skilltree.Talent;
import com.cheemsquest.persistence.DungeonRun;
import com.cheemsquest.persistence.Enemy;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.Item;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.random.RandomGenerator;

@Component
@RequiredArgsConstructor
class Robbery {

    private final RandomGenerator rng;
    private final ItemRewards itemRewards;

    void pickPockets(GameCharacter character, Enemy enemy, String enemyName, DungeonRun run, GameLog log) {
        log.add("Yoink! " + character.getName() + " goes through " + enemyName + "'s pockets.");
        int rank = Math.max(1, character.rankOf(Talent.STEAL));
        int gold = Math.max(1, enemy.goldDrop().roll(rng) * (rank + 1) / 4);
        Optional<Item> item = enemy.lootTable().boosted(character.luckRewardPercent()).roll(rng);
        if (run == null) {
            Rewards.grantGold(character, gold, log);
            item.ifPresent(found -> itemRewards.grant(character, found,
                    "Yoink! " + character.getName() + " pockets " + found.getName() + " (" + found.getRarity() + ").",
                    log));
            return;
        }
        Rewards.stashGold(character, run, gold, log);
        item.ifPresent(found -> {
            run.stash(found);
            log.add("Yoink! " + character.getName() + " pockets " + found.getName() + " (" + found.getRarity()
                    + "). Into the bag it goes.");
        });
    }
}
