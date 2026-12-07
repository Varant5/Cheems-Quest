package com.cheemsquest.domain;

import com.cheemsquest.persistence.DungeonRun;
import com.cheemsquest.persistence.DungeonRunRepository;
import com.cheemsquest.persistence.Enemy;
import com.cheemsquest.persistence.EnemyRepository;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.random.RandomGenerator;

@Component
@RequiredArgsConstructor
class LootListener {

    private final EnemyRepository enemies;
    private final GameCharacterRepository characters;
    private final DungeonRunRepository runs;
    private final RandomGenerator rng;
    private final ItemRewards itemRewards;

    @EventListener
    @Order(ListenerOrder.LOOT)
    void onEnemyDefeated(EnemyDefeatedEvent event) {
        Enemy enemy = enemies.findById(event.enemyCode())
                .orElseThrow(() -> new IllegalStateException("Enemy " + event.enemyCode() + " is missing"));
        GameCharacter character = characters.findById(event.characterId())
                .orElseThrow(() -> new NotFoundException("Character " + event.characterId() + " not found"));

        if (event.dungeonRunId() != null) {
            DungeonRun run = runs.findById(event.dungeonRunId())
                    .orElseThrow(() -> new IllegalStateException("Dungeon run " + event.dungeonRunId() + " is missing"));
            Rewards.stashGold(character, run, enemy.goldDrop().roll(rng), event.log());
            enemy.lootTable().boosted(character.luckRewardPercent()).roll(rng).ifPresent(item -> {
                run.stash(item);
                event.log().add("Loot! " + event.enemyName() + " drops " + item.getName() + " ("
                        + item.getRarity() + "). Into the bag it goes.");
            });
            return;
        }
        Rewards.grantGold(character, enemy.goldDrop().roll(rng), event.log());
        enemy.lootTable().boosted(character.luckRewardPercent()).roll(rng).ifPresent(item -> itemRewards.grant(
                character, item,
                "Loot! " + event.enemyName() + " drops " + item.getName() + " (" + item.getRarity() + ").",
                event.log()));
    }
}
