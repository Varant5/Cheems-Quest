package com.cheemsquest.domain;

import com.cheemsquest.persistence.DungeonRun;
import com.cheemsquest.persistence.DungeonRunRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.random.RandomGenerator;

@Component
@RequiredArgsConstructor
class MaterialDropListener {

    private final DungeonRunRepository runs;
    private final RandomGenerator rng;

    @EventListener
    @Order(ListenerOrder.MATERIAL)
    void onEnemyDefeated(EnemyDefeatedEvent event) {
        if (event.dungeonRunId() == null) {
            return;
        }
        DungeonRun run = runs.findById(event.dungeonRunId())
                .orElseThrow(() -> new IllegalStateException("Dungeon run " + event.dungeonRunId() + " is missing"));
        run.getDungeon().materialDrops().roll(rng).ifPresent(item -> {
            run.stash(item);
            event.log().add("Something glitters in the rubble: " + item.getName() + " (" + item.getRarity()
                    + "). Into the bag it goes.");
        });
    }
}
