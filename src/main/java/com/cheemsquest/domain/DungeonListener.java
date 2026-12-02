package com.cheemsquest.domain;

import com.cheemsquest.engine.combat.BattleStatus;
import com.cheemsquest.engine.dungeon.RunStatus;
import com.cheemsquest.persistence.DungeonRun;
import com.cheemsquest.persistence.DungeonRunRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class DungeonListener {

    private final DungeonRunRepository runs;

    @EventListener
    void onDungeonFightEnded(DungeonFightEndedEvent event) {
        DungeonRun run = runs.findById(event.runId())
                .orElseThrow(() -> new IllegalStateException("Dungeon run " + event.runId() + " is missing"));
        String dungeon = run.getDungeon().getName();
        String hero = run.getCharacter().getName();
        if (event.outcome() == BattleStatus.DEFEAT) {
            run.end(RunStatus.FAILED);
            event.log().add("The tunnels of " + dungeon + " shift behind " + hero + ". This run is over.");
            return;
        }
        run.clearCurrentRoom();
        if (run.getCurrentRoom().equals(run.layout().boss().id())) {
            run.end(RunStatus.CLEARED);
            event.log().add(dungeon + " cleared! " + hero + " climbs out into the sunlight. Much hero.");
        } else {
            event.log().add("Room cleared. Pick the next tunnel.");
        }
    }
}
