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
import com.cheemsquest.engine.dungeon.Treasure;
import com.cheemsquest.engine.model.Stats;
import com.cheemsquest.persistence.DungeonRepository;
import com.cheemsquest.persistence.EncounterRepository;
import com.cheemsquest.persistence.Enemy;
import com.cheemsquest.persistence.EnemyRepository;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class DungeonRoomApiTest {

    private static final int LEVEL_FOUR_EXP = 300;
    private static final String ROOM_CLEARED = "Room cleared. Pick the next tunnel.";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SettableRandom rng;

    @Autowired
    private TransactionTemplate transaction;

    @Autowired
    private DungeonRepository dungeons;

    @Autowired
    private EnemyRepository enemies;

    @Autowired
    private EncounterRepository encounters;

    @Autowired
    private GameCharacterRepository characters;

    @Autowired
    private JdbcTemplate jdbc;

    private MockMvc mvc;

    private String id;

    private DungeonBlueprint blueprint;

    @BeforeEach
    void readyAtTheMines() throws Exception {
        rng.reset();
        mvc = TestPlayers.newPlayer(context);
        id = TestPlayers.createCharacter(mvc);
        TestPlayers.gainExperience(context, id, LEVEL_FOUR_EXP);
        TestPlayers.teleport(context, id, "ECHO_CAVE");
        blueprint = transaction.execute(status -> dungeons.findById("BONK_MINES").orElseThrow().blueprint());
    }

    @Test
    void fightRoomStartsAnEncounterWithTheRoomsEnemies() throws Exception {
        long seed = seedWhere(layout -> true);
        Room entrance = layout(seed).entrances().getFirst();
        startRun(seed);

        enterRoom("0-0")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("FIGHT"))
                .andExpect(jsonPath("$.log[0]", startsWith("A dark tunnel. ")))
                .andExpect(jsonPath("$.encounter.enemies.length()").value(entrance.enemies().size()))
                .andExpect(jsonPath("$.encounter.enemies[0].code").value(entrance.enemies().getFirst()))
                .andExpect(jsonPath("$.encounter.enemies[0].maxHp").value(maxHp(entrance.enemies().getFirst(), 100)))
                .andExpect(jsonPath("$.run.currentRoom").value("0-0"))
                .andExpect(jsonPath("$.run.layers[0][0].state").value("CURRENT"))
                .andExpect(jsonPath("$.run.layers[0][1].state").value("LOCKED"));
    }

    @Test
    void roomsMustBeReachableAndFightsFinished() throws Exception {
        startRun(seedWhere(layout -> true));

        enterRoom("1-0")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Room 1-0 is out of reach. Clear your room and follow its tunnels."));
        enterRoom("9-9")
                .andExpect(status().isNotFound());

        enterRoom("0-0").andExpect(status().isOk());
        enterRoom("0-1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Finish the fight first. Much bonk, then much explore."));
    }

    @Test
    void winningTheFightClearsTheRoomAndOpensItsTunnels() throws Exception {
        long seed = seedWhere(layout -> layout.entrances().getFirst().enemies().size() == 1);
        DungeonLayout layout = layout(seed);
        startRun(seed);
        enterRoom("0-0");
        setEnemyHp(1);

        bonk()
                .andExpect(jsonPath("$.status").value("VICTORY"))
                .andExpect(jsonPath("$.log", hasItem(ROOM_CLEARED)));

        String run = mvc.perform(get("/api/characters/{id}/dungeon", id))
                .andExpect(jsonPath("$.layers[0][0].state").value("CURRENT"))
                .andReturn().getResponse().getContentAsString();
        for (Room next : layout.nextRooms(layout.entrances().getFirst())) {
            String state = JsonPath.read(run, "$.layers[1][" + next.column() + "].state");
            assertThat(state).isEqualTo("AVAILABLE");
        }
    }

    @Test
    void eliteRoomsHitHarderAndPayMoreExp() throws Exception {
        long seed = seedWhere(layout -> singleFoeEntranceLeadsTo(layout, RoomType.ELITE)
                && firstNext(layout, RoomType.ELITE).enemies().size() == 1);
        Room elite = firstNext(layout(seed), RoomType.ELITE);
        int power = 100 + 10 + 50;
        assertThat(elite.powerPercent()).isEqualTo(power);
        startRun(seed);
        clearEntrance();

        enterRoom(elite.id())
                .andExpect(jsonPath("$.type").value("ELITE"))
                .andExpect(jsonPath("$.log[0]", startsWith("Much glow! An elite pack: ")))
                .andExpect(jsonPath("$.encounter.enemies[0].maxHp").value(maxHp(elite.enemies().getFirst(), power)));
        setEnemyHp(1);

        int exp = Stats.scale(enemy(elite.enemies().getFirst()).getExpReward(), power);
        bonk().andExpect(jsonPath("$.log", hasItem("Cheems gains " + exp + " EXP.")));
    }

    @Test
    void treasureFromTheRoomSeedGoesStraightToCheems() throws Exception {
        long seed = seedWhere(layout -> singleFoeEntranceLeadsTo(layout, RoomType.TREASURE));
        Room room = firstNext(layout(seed), RoomType.TREASURE);
        Treasure treasure = transaction.execute(status ->
                dungeons.findById("BONK_MINES").orElseThrow().rollTreasure(room.seed()));
        startRun(seed);
        clearEntrance();
        int goldBefore = gold();

        enterRoom(room.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("TREASURE"))
                .andExpect(jsonPath("$.encounter").doesNotExist())
                .andExpect(jsonPath("$.log[0]").value("Cheems opens a dusty mine cart. Much shiny!"))
                .andExpect(jsonPath("$.run.layers[1][" + room.column() + "].state").value("CURRENT"));

        assertThat(gold()).isEqualTo(goldBefore + treasure.gold());
        mvc.perform(get("/api/characters/{id}/inventory", id))
                .andExpect(jsonPath("$.items[*].code", hasItem(treasure.itemCode())));
    }

    @Test
    void restRoomHealsAThirdOfMaxHp() throws Exception {
        long seed = seedWhere(layout -> singleFoeEntranceLeadsTo(layout, RoomType.REST));
        Room room = firstNext(layout(seed), RoomType.REST);
        startRun(seed);
        clearEntrance();
        TestPlayers.update(context, id, character -> character.updateHp(10));

        String body = enterRoom(room.id())
                .andExpect(jsonPath("$.type").value("REST"))
                .andReturn().getResponse().getContentAsString();

        int maxHp = JsonPath.read(body, "$.maxHp");
        int healed = (int) Math.ceil(maxHp * 0.3);
        assertThat((int) JsonPath.read(body, "$.hp")).isEqualTo(10 + healed);
        assertThat((String) JsonPath.read(body, "$.log[0]"))
                .isEqualTo("Cheems naps next to a warm lantern. +" + healed + " HP.");
    }

    @Test
    void faintingEndsTheRun() throws Exception {
        startRun(seedWhere(layout -> true));
        enterRoom("0-0");
        TestPlayers.update(context, id, character -> character.updateHp(1));

        bonk()
                .andExpect(jsonPath("$.status").value("DEFEAT"))
                .andExpect(jsonPath("$.log", hasItem("The tunnels of Bonk Mines shift behind Cheems. This run is over.")));

        mvc.perform(get("/api/characters/{id}/dungeon", id)).andExpect(status().isNotFound());
        mvc.perform(get("/api/characters/{id}", id)).andExpect(jsonPath("$.location.code").value("CHEEMS_DOGHOUSE"));
    }

    @Test
    void beatingTheBossClearsTheMines() throws Exception {
        startRun(seedWhere(layout -> true));
        UUID runId = jdbc.queryForObject("select id from dungeon_run where character_id = ? and status = 'ACTIVE'",
                UUID.class, UUID.fromString(id));
        jdbc.update("update dungeon_run set current_room = '4-0' where id = ?", runId);
        jdbc.update("insert into dungeon_run_room (run_id, room_id) values (?, '4-0')", runId);

        enterRoom("5-0")
                .andExpect(jsonPath("$.type").value("BOSS"))
                .andExpect(jsonPath("$.encounter.enemies[0].code").value("GOLD_DIGGER_DOGE"))
                .andExpect(jsonPath("$.encounter.enemies[0].maxHp").value(130))
                .andExpect(jsonPath("$.log[0]").value(
                        "The ground shakes. Gold Digger Doge blocks the path! Such hoard, very guard."));
        setEnemyHp(1);

        bonk()
                .andExpect(jsonPath("$.status").value("VICTORY"))
                .andExpect(jsonPath("$.log", hasItem("Bonk Mines cleared! Cheems climbs out into the sunlight. Much hero.")));

        assertThat(jdbc.queryForObject("select status from dungeon_run where id = ?", String.class, runId))
                .isEqualTo("CLEARED");
        mvc.perform(get("/api/characters/{id}/dungeon", id)).andExpect(status().isNotFound());
    }

    private void clearEntrance() throws Exception {
        enterRoom("0-0").andExpect(status().isOk());
        setEnemyHp(1);
        bonk().andExpect(jsonPath("$.log", hasItem(ROOM_CLEARED)));
    }

    private static boolean singleFoeEntranceLeadsTo(DungeonLayout layout, RoomType type) {
        Room entrance = layout.entrances().getFirst();
        return entrance.enemies().size() == 1
                && layout.nextRooms(entrance).stream().anyMatch(room -> room.type() == type);
    }

    private static Room firstNext(DungeonLayout layout, RoomType type) {
        return layout.nextRooms(layout.entrances().getFirst()).stream()
                .filter(room -> room.type() == type)
                .findFirst()
                .orElseThrow();
    }

    private long seedWhere(Predicate<DungeonLayout> wanted) {
        return LongStream.range(0, 100_000)
                .filter(seed -> wanted.test(layout(seed)))
                .findFirst()
                .orElseThrow();
    }

    private DungeonLayout layout(long seed) {
        return DungeonGenerator.generate(blueprint, seed);
    }

    private Enemy enemy(String code) {
        return enemies.findById(code).orElseThrow();
    }

    private int maxHp(String enemyCode, int power) {
        return Stats.scale(enemy(enemyCode).getMaxHp(), power);
    }

    private int gold() {
        return characters.findById(UUID.fromString(id)).orElseThrow().getGold();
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

    private void startRun(long seed) throws Exception {
        mvc.perform(post("/api/characters/{id}/dungeon", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dungeon\": \"BONK_MINES\", \"seed\": " + seed + "}"))
                .andExpect(status().isCreated());
    }

    private ResultActions enterRoom(String roomId) throws Exception {
        return mvc.perform(post("/api/characters/{id}/dungeon/rooms/{roomId}", id, roomId));
    }

    private ResultActions bonk() throws Exception {
        return mvc.perform(post("/api/characters/{id}/encounter/action", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"skill\": \"BONK\", \"target\": 0}"));
    }
}
