package com.cheemsquest.api;

import com.cheemsquest.TestRandomConfiguration;
import com.cheemsquest.TestRandomConfiguration.SettableRandom;
import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.engine.combat.BattleStatus;
import com.cheemsquest.engine.dungeon.DungeonBlueprint;
import com.cheemsquest.engine.dungeon.DungeonGenerator;
import com.cheemsquest.engine.dungeon.DungeonLayout;
import com.cheemsquest.engine.dungeon.Room;
import com.cheemsquest.engine.dungeon.RoomType;
import com.cheemsquest.engine.dungeon.SneakCheck;
import com.cheemsquest.engine.dungeon.Treasure;
import com.cheemsquest.engine.skilltree.Passive;
import com.cheemsquest.persistence.DungeonRepository;
import com.cheemsquest.persistence.EncounterRepository;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;
import java.util.function.ToIntFunction;
import java.util.stream.LongStream;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class VaultApiTest {

    private static final int LEVEL_NINE_EXP = 1800;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SettableRandom rng;

    @Autowired
    private TransactionTemplate transaction;

    @Autowired
    private DungeonRepository dungeons;

    @Autowired
    private EncounterRepository encounters;

    @Autowired
    private GameCharacterRepository characters;

    private MockMvc mvc;

    private String id;

    private DungeonBlueprint blueprint;

    private int agility;

    @BeforeEach
    void readyInTheDen() throws Exception {
        rng.reset();
        mvc = TestPlayers.newPlayer(context);
        id = TestPlayers.createCharacter(mvc, "Sneaky", "ROGUE");
        TestPlayers.gainExperience(context, id, LEVEL_NINE_EXP);
        TestPlayers.teleport(context, id, "THIEVES_DEN");
        blueprint = transaction.execute(status -> dungeons.findById("BORK_BANK_VAULT").orElseThrow().blueprint());
        agility = read(character -> character.attributes().agility());
    }

    @Test
    void theVaultOpensFromTheDenAtLevelNine() throws Exception {
        mvc.perform(get("/api/dungeons"))
                .andExpect(jsonPath("$[?(@.code == 'BORK_BANK_VAULT')].entranceCode").value("THIEVES_DEN"))
                .andExpect(jsonPath("$[?(@.code == 'BORK_BANK_VAULT')].requiredLevel").value(9));
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.location.features[*].feature", hasItem("DUNGEON")));
    }

    @Test
    void sneakingPastTheGuardsSkipsTheFight() throws Exception {
        Room room = startAt(RoomType.GUARD_POST, true);

        enterRoom(room.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("GUARD_POST"))
                .andExpect(jsonPath("$.encounter").doesNotExist())
                .andExpect(jsonPath("$.log[0]").value("Guards ahead. Sneaky tries to tiptoe past ("
                        + SneakCheck.chancePercent(agility) + "% chance)."))
                .andExpect(jsonPath("$.log", hasItem(
                        "Nobody looks up from their snacks. Sneaky slips by unseen. Very shadow.")))
                .andExpect(jsonPath("$.run.layers[1][" + room.column() + "].state").value("CURRENT"));
    }

    @Test
    void aCreakingFloorboardWakesTheGuards() throws Exception {
        Room room = startAt(RoomType.GUARD_POST, false);

        enterRoom(room.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encounter.status").value("PLAYER_TURN"))
                .andExpect(jsonPath("$.log", hasItem("A floorboard creaks. Much loud.")))
                .andExpect(jsonPath("$.log[2]", startsWith("ALARM! ")));
    }

    @Test
    void aPickedLockPaysDoubleGold() throws Exception {
        Room room = startAt(RoomType.LOCKED_CHEST, true);
        Treasure treasure = transaction.execute(status ->
                dungeons.findById("BORK_BANK_VAULT").orElseThrow().rollTreasure(room.seed()));
        int bagBefore = bagGold();

        enterRoom(room.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encounter").doesNotExist())
                .andExpect(jsonPath("$.log", hasItem("Click! The lock gives up. Such skill. Very loot.")))
                .andExpect(jsonPath("$.run.bag.gold").value(bagBefore + 2 * treasure.gold()))
                .andExpect(jsonPath("$.run.bag.items[*].code", hasItem(treasure.itemCode())));
    }

    @Test
    void aBrokenLockpickRingsTheAlarm() throws Exception {
        Room room = startAt(RoomType.LOCKED_CHEST, false);

        enterRoom(room.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encounter.status").value("PLAYER_TURN"))
                .andExpect(jsonPath("$.log", hasItem("Snap! The lockpick breaks and a bell starts ringing.")));
    }

    @Test
    void aSpottedTripwireCostsNothing() throws Exception {
        Room room = startAt(RoomType.TRAP, true);
        int hpBefore = read(GameCharacter::getCurrentHp);

        enterRoom(room.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hp").value(hpBefore))
                .andExpect(jsonPath("$.run.layers[1][" + room.column() + "].state").value("CURRENT"));
    }

    @Test
    void aMissedTripwireHurtsButNeverKnocksOut() throws Exception {
        Room room = startAt(RoomType.TRAP, false);
        int hpBefore = read(GameCharacter::getCurrentHp);
        int damage = Math.min(Passive.percentOf(read(character -> character.stats().maxHp()), 20), hpBefore - 1);

        enterRoom(room.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hp").value(hpBefore - damage))
                .andExpect(jsonPath("$.log", hasItem("CLANG! A swinging sack of coins hits Sneaky for " + damage
                        + " HP. Such irony.")));
    }

    private Room startAt(RoomType type, boolean sneaky) throws Exception {
        long seed = LongStream.range(0, 100_000)
                .filter(candidate -> nextRoom(layout(candidate), type, sneaky) != null)
                .findFirst()
                .orElseThrow();
        Room room = nextRoom(layout(seed), type, sneaky);
        mvc.perform(post("/api/characters/{id}/dungeon", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dungeon\": \"BORK_BANK_VAULT\", \"seed\": " + seed + "}"))
                .andExpect(status().isCreated());
        enterRoom("0-0").andExpect(status().isOk());
        setEnemyHp(1);
        mvc.perform(post("/api/characters/{id}/encounter/action", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"skill\": \"SNEAKY_NIBBLE\", \"target\": 0}"))
                .andExpect(jsonPath("$.status").value("VICTORY"));
        return room;
    }

    private Room nextRoom(DungeonLayout layout, RoomType type, boolean sneaky) {
        Room entrance = layout.entrances().getFirst();
        if (entrance.enemies().size() != 1) {
            return null;
        }
        return layout.nextRooms(entrance).stream()
                .filter(room -> room.type() == type && SneakCheck.passes(agility, room.seed()) == sneaky)
                .findFirst()
                .orElse(null);
    }

    private DungeonLayout layout(long seed) {
        return DungeonGenerator.generate(blueprint, seed);
    }

    private int read(ToIntFunction<GameCharacter> value) {
        return transaction.execute(status ->
                value.applyAsInt(characters.findById(UUID.fromString(id)).orElseThrow()));
    }

    private int bagGold() throws Exception {
        String run = mvc.perform(get("/api/characters/{id}/dungeon", id)).andReturn().getResponse().getContentAsString();
        return JsonPath.read(run, "$.bag.gold");
    }

    private void setEnemyHp(int hp) {
        transaction.executeWithoutResult(status -> {
            var encounter = encounters.findByCharacterIdAndStatus(UUID.fromString(id), BattleStatus.PLAYER_TURN)
                    .orElseThrow();
            for (int i = 0; i < encounter.getEnemies().size(); i++) {
                encounter.updateEnemyHp(i, hp);
            }
        });
    }

    private ResultActions enterRoom(String roomId) throws Exception {
        return mvc.perform(post("/api/characters/{id}/dungeon/rooms/{roomId}", id, roomId));
    }
}
