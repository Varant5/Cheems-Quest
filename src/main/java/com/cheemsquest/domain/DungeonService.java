package com.cheemsquest.domain;

import com.cheemsquest.engine.dungeon.DungeonLayout;
import com.cheemsquest.engine.dungeon.Room;
import com.cheemsquest.engine.dungeon.RoomType;
import com.cheemsquest.engine.dungeon.RunStatus;
import com.cheemsquest.engine.dungeon.SneakCheck;
import com.cheemsquest.engine.dungeon.Treasure;
import com.cheemsquest.engine.skilltree.Passive;
import com.cheemsquest.persistence.Dungeon;
import com.cheemsquest.persistence.DungeonRepository;
import com.cheemsquest.persistence.DungeonRun;
import com.cheemsquest.persistence.DungeonRunRepository;
import com.cheemsquest.persistence.Enemy;
import com.cheemsquest.persistence.EnemyRepository;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.Item;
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

    static final int LOCKED_CHEST_GOLD_MULTIPLIER = 2;
    static final int TRAP_DAMAGE_PERCENT = 20;

    private static final String COLLAPSED = "These tunnels have collapsed since your last visit. Abandon the run.";

    private final DungeonRepository dungeons;
    private final DungeonRunRepository runs;
    private final GameCharacterRepository characters;
    private final EnemyRepository enemies;
    private final EncounterService encounterService;
    private final DungeonRewards dungeonRewards;
    private final RandomGenerator rng;

    @Transactional(readOnly = true)
    public List<DungeonView> list() {
        return dungeons.findAllByOrderByRequiredLevelAscCodeAsc().stream().map(DungeonView::from).toList();
    }

    @Transactional(readOnly = true)
    public DungeonRunView current(UUID characterId) {
        DungeonRun run = loadActive(characterId);
        if (run.isLayoutOutdated()) {
            throw new GameRuleException(COLLAPSED);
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
    public DungeonRoomView enterRoom(UUID characterId, String roomId) {
        DungeonRun run = loadActive(characterId);
        GameCharacter character = run.getCharacter();
        if (run.isLayoutOutdated()) {
            throw new GameRuleException(COLLAPSED);
        }
        if (encounterService.findActive(characterId).isPresent()) {
            throw new GameRuleException("Finish the fight first. Much bonk, then much explore.");
        }
        DungeonLayout layout = run.layout();
        Room room = layout.room(roomId)
                .orElseThrow(() -> new NotFoundException("No room " + roomId + " in " + run.getDungeon().getName()));
        if (!layout.choices(run.getCurrentRoom(), run.getClearedRooms()).contains(room)) {
            throw new GameRuleException("Room " + roomId + " is out of reach. Clear your room and follow its tunnels.");
        }
        run.enter(room.id());

        GameLog log = new GameLog();
        EncounterView encounter = switch (room.type()) {
            case FIGHT, ELITE, BOSS -> startFight(character, run, room, log);
            case TREASURE -> {
                openTreasure(character, run, room, log);
                yield null;
            }
            case REST -> {
                rest(character, run, log);
                yield null;
            }
            case LOCKED_CHEST -> pickLock(character, run, room, log);
            case TRAP -> {
                springTrap(character, run, room, log);
                yield null;
            }
            case GUARD_POST -> sneakPast(character, run, room, log);
        };
        return new DungeonRoomView(room.id(), room.type(), log.lines(), character.getCurrentHp(),
                character.stats().maxHp(), encounter, DungeonRunView.from(run));
    }

    private EncounterView startFight(GameCharacter character, DungeonRun run, Room room, GameLog log) {
        List<Enemy> foes = room.enemies().stream()
                .map(code -> enemies.findById(code)
                        .orElseThrow(() -> new IllegalStateException("Enemy " + code + " is missing")))
                .toList();
        EncounterView encounter = encounterService.startDungeonFight(character, foes, run, room.powerPercent());
        log.add(switch (room.type()) {
            case ELITE -> "Much glow! An elite pack: " + encounter.introduction();
            case BOSS -> "The ground shakes. " + encounter.introduction() + " Such hoard, very guard.";
            case LOCKED_CHEST, GUARD_POST -> "ALARM! " + encounter.introduction();
            default -> "A dark tunnel. " + encounter.introduction();
        });
        return encounter;
    }

    private void openTreasure(GameCharacter character, DungeonRun run, Room room, GameLog log) {
        log.add(character.getName() + " opens a dusty mine cart. Much shiny!");
        lootTreasure(run, room, 1, log);
    }

    private void lootTreasure(DungeonRun run, Room room, int goldMultiplier, GameLog log) {
        Treasure treasure = run.getDungeon().rollTreasure(room.seed());
        int gold = treasure.gold() * goldMultiplier;
        if (gold > 0) {
            run.stashGold(gold);
            log.add(gold + " gold goes into the bag.");
        }
        Item item = run.getDungeon().treasureItem(treasure.itemCode());
        run.stash(item);
        log.add("Treasure! " + item.getName() + " (" + item.getRarity() + "). Into the bag it goes.");
        run.clearCurrentRoom();
    }

    private EncounterView pickLock(GameCharacter character, DungeonRun run, Room room, GameLog log) {
        int agility = character.attributes().agility();
        log.add(character.getName() + " finds a locked chest and pulls out a lockpick ("
                + SneakCheck.chancePercent(agility) + "% chance).");
        if (SneakCheck.passes(agility, room.seed())) {
            log.add("Click! The lock gives up. Such skill. Very loot.");
            lootTreasure(run, room, LOCKED_CHEST_GOLD_MULTIPLIER, log);
            return null;
        }
        log.add("Snap! The lockpick breaks and a bell starts ringing.");
        return startFight(character, run, room, log);
    }

    private void springTrap(GameCharacter character, DungeonRun run, Room room, GameLog log) {
        int agility = character.attributes().agility();
        log.add("A tripwire glints in the dark (" + SneakCheck.chancePercent(agility) + "% chance to spot it).");
        if (SneakCheck.passes(agility, room.seed())) {
            log.add(character.getName() + " steps over it like a true professional. Much sneaky.");
        } else {
            int damage = Math.min(Passive.percentOf(character.stats().maxHp(), TRAP_DAMAGE_PERCENT),
                    character.getCurrentHp() - 1);
            character.updateHp(character.getCurrentHp() - damage);
            log.add("CLANG! A swinging sack of coins hits " + character.getName() + " for " + damage
                    + " HP. Such irony.");
        }
        run.clearCurrentRoom();
    }

    private EncounterView sneakPast(GameCharacter character, DungeonRun run, Room room, GameLog log) {
        int agility = character.attributes().agility();
        log.add("Guards ahead. " + character.getName() + " tries to tiptoe past ("
                + SneakCheck.chancePercent(agility) + "% chance).");
        if (SneakCheck.passes(agility, room.seed())) {
            log.add("Nobody looks up from their snacks. " + character.getName() + " slips by unseen. Very shadow.");
            run.clearCurrentRoom();
            return null;
        }
        log.add("A floorboard creaks. Much loud.");
        return startFight(character, run, room, log);
    }

    private void rest(GameCharacter character, DungeonRun run, GameLog log) {
        int maxHp = character.stats().maxHp();
        int healed = Math.min(Passive.percentOf(maxHp, GameRules.DUNGEON_REST_HEAL_PERCENT),
                maxHp - character.getCurrentHp());
        character.updateHp(character.getCurrentHp() + healed);
        log.add(healed > 0
                ? character.getName() + " naps next to a warm lantern. +" + healed + " HP."
                : character.getName() + " sits by a warm lantern. Already full of energy.");
        run.clearCurrentRoom();
    }

    @Transactional
    public DungeonExitView abandon(UUID characterId) {
        DungeonRun run = loadActive(characterId);
        if (encounterService.findActive(characterId).isPresent()) {
            throw new GameRuleException("You can't run from a fight. Bonk first, leave later.");
        }
        GameLog log = new GameLog();
        String hero = run.getCharacter().getName();
        boolean atEntrance = run.getCurrentRoom() == null;
        if (atEntrance || run.isLayoutOutdated() || isResting(run)) {
            log.add(hero + " follows the lantern light back to " + run.getDungeon().getEntrance().getName() + ".");
            if (!atEntrance) {
                dungeonRewards.emptyBag(run, log);
            }
        } else {
            log.add(hero + " flees " + run.getDungeon().getName() + " in a hurry. Only rest rooms have a safe way out.");
            dungeonRewards.loseBag(run, log);
        }
        run.end(RunStatus.ABANDONED);
        return new DungeonExitView(log.lines(), DungeonRunView.from(run));
    }

    private static boolean isResting(DungeonRun run) {
        return run.getCurrentRoom() != null
                && run.layout().room(run.getCurrentRoom()).orElseThrow().type() == RoomType.REST;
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
