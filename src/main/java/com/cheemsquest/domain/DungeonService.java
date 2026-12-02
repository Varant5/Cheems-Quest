package com.cheemsquest.domain;

import com.cheemsquest.engine.dungeon.RunStatus;
import com.cheemsquest.persistence.Dungeon;
import com.cheemsquest.persistence.DungeonRepository;
import com.cheemsquest.persistence.DungeonRun;
import com.cheemsquest.persistence.DungeonRunRepository;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.random.RandomGenerator;

@Service
@RequiredArgsConstructor
public class DungeonService {

    public static final long MAX_SEED = 999_999_999L;

    private final DungeonRepository dungeons;
    private final DungeonRunRepository runs;
    private final GameCharacterRepository characters;
    private final EncounterService encounterService;
    private final RandomGenerator rng;

    @Transactional(readOnly = true)
    public List<DungeonView> list() {
        return dungeons.findAllByOrderByRequiredLevelAscCodeAsc().stream().map(DungeonView::from).toList();
    }

    @Transactional(readOnly = true)
    public DungeonRunView current(UUID characterId) {
        DungeonRun run = loadActive(characterId);
        if (run.isLayoutOutdated()) {
            throw new GameRuleException("These tunnels have collapsed since your last visit. Abandon the run.");
        }
        return DungeonRunView.from(run);
    }

    @Transactional
    public DungeonRunView start(UUID characterId, String dungeonCode, Long seed) {
        GameCharacter character = characters.findById(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " not found"));
        Dungeon dungeon = dungeons.findById(dungeonCode)
                .orElseThrow(() -> new NotFoundException("Dungeon " + dungeonCode + " not found"));
        if (encounterService.findActive(characterId).isPresent()) {
            throw new GameRuleException("No time for dungeons mid-fight. Such danger!");
        }
        findActive(characterId).ifPresent(active -> {
            throw new GameRuleException(character.getName() + " is already exploring "
                    + active.getDungeon().getName() + ".");
        });
        if (!character.getLocation().getCode().equals(dungeon.getEntrance().getCode())) {
            throw new GameRuleException("The entrance to " + dungeon.getName() + " is in "
                    + dungeon.getEntrance().getName() + ".");
        }
        if (character.getLevel() < dungeon.getRequiredLevel()) {
            throw new GameRuleException(dungeon.getName() + " needs level " + dungeon.getRequiredLevel()
                    + ". Much dark, very danger.");
        }
        long runSeed = seed != null ? seed : (long) (rng.nextDouble() * (MAX_SEED + 1));
        return DungeonRunView.from(runs.saveAndFlush(new DungeonRun(character, dungeon, runSeed)));
    }

    @Transactional
    public DungeonRunView abandon(UUID characterId) {
        DungeonRun run = loadActive(characterId);
        if (encounterService.findActive(characterId).isPresent()) {
            throw new GameRuleException("You can't run from a fight. Bonk first, leave later.");
        }
        run.end(RunStatus.ABANDONED);
        return DungeonRunView.from(run);
    }

    Optional<DungeonRun> findActive(UUID characterId) {
        return runs.findByCharacterIdAndStatus(characterId, RunStatus.ACTIVE);
    }

    private DungeonRun loadActive(UUID characterId) {
        if (!characters.existsById(characterId)) {
            throw new NotFoundException("Character " + characterId + " not found");
        }
        return findActive(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " is not in a dungeon"));
    }
}
