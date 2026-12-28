package com.cheemsquest.api;

import com.cheemsquest.TestRandomConfiguration;
import com.cheemsquest.TestRandomConfiguration.SettableRandom;
import com.cheemsquest.TestcontainersConfiguration;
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
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class DungeonApiTest {

    private static final int LEVEL_FOUR_EXP = 300;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SettableRandom rng;

    private MockMvc mvc;

    private String id;

    @BeforeEach
    void createCharacter() throws Exception {
        rng.reset();
        mvc = TestPlayers.newPlayer(context);
        id = TestPlayers.createCharacter(mvc);
    }

    @Test
    void listsDungeonsWithTheirEntrances() throws Exception {
        mvc.perform(get("/api/dungeons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("BONK_MINES"))
                .andExpect(jsonPath("$[0].entranceCode").value("ECHO_CAVE"))
                .andExpect(jsonPath("$[0].requiredLevel").value(4))
                .andExpect(jsonPath("$[0].layers").value(6))
                .andExpect(jsonPath("$[1].code").value("FORBIDDEN_ARCHIVE"))
                .andExpect(jsonPath("$[1].entranceCode").value("FORBIDDEN_SECTION"));
    }

    @Test
    void startsARunAtTheEntrance() throws Exception {
        readyAtTheMines(id);

        start("{\"dungeon\": \"BONK_MINES\", \"seed\": 42}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dungeon").value("BONK_MINES"))
                .andExpect(jsonPath("$.name").value("Bonk Mines"))
                .andExpect(jsonPath("$.seed").value(42))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.currentRoom").value(nullValue()))
                .andExpect(jsonPath("$.bag.gold").value(0))
                .andExpect(jsonPath("$.bag.items", hasSize(0)))
                .andExpect(jsonPath("$.layers", hasSize(6)))
                .andExpect(jsonPath("$.layers[0][*].type", everyItem(is("FIGHT"))))
                .andExpect(jsonPath("$.layers[0][*].state", everyItem(is("AVAILABLE"))))
                .andExpect(jsonPath("$.layers[1][*].type", everyItem(nullValue())))
                .andExpect(jsonPath("$.layers[1][*].state", everyItem(is("LOCKED"))))
                .andExpect(jsonPath("$.layers[5][0].id").value("5-0"))
                .andExpect(jsonPath("$.layers[5][0].type").value("BOSS"));

        mvc.perform(get("/api/characters/{id}/dungeon", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seed").value(42));
    }

    @Test
    void sameSeedDigsTheSameMinesForEveryone() throws Exception {
        readyAtTheMines(id);
        MockMvc otherPlayer = TestPlayers.newPlayer(context);
        String otherId = TestPlayers.createCharacter(otherPlayer);
        readyAtTheMines(otherId);

        String mine = layers(start("{\"dungeon\": \"BONK_MINES\", \"seed\": 123456}"));
        String theirs = layers(otherPlayer.perform(post("/api/characters/{id}/dungeon", otherId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"dungeon\": \"BONK_MINES\", \"seed\": 123456}")));

        assertThat(theirs).isEqualTo(mine);
    }

    @Test
    void rollsASeedWhenNoneIsGiven() throws Exception {
        readyAtTheMines(id);
        rng.set(0.25);

        start("{\"dungeon\": \"BONK_MINES\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.seed").value(250_000_000));
    }

    @Test
    void entranceIsInEchoCave() throws Exception {
        TestPlayers.gainExperience(context, id, LEVEL_FOUR_EXP);

        start("{\"dungeon\": \"BONK_MINES\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("The entrance to Bonk Mines is in Echo Cave."));
    }

    @Test
    void minesNeedLevelFour() throws Exception {
        TestPlayers.teleport(context, id, "ECHO_CAVE");

        start("{\"dungeon\": \"BONK_MINES\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Bonk Mines needs level 4. Much dark, very danger."));
    }

    @Test
    void oneRunAtATime() throws Exception {
        readyAtTheMines(id);
        start("{\"dungeon\": \"BONK_MINES\"}").andExpect(status().isCreated());

        start("{\"dungeon\": \"BONK_MINES\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cheems is already exploring Bonk Mines."));
    }

    @Test
    void noDungeonsMidFight() throws Exception {
        TestPlayers.gainExperience(context, id, LEVEL_FOUR_EXP);
        TestPlayers.giveItem(context, id, "HEADLAMP_HAT");
        TestPlayers.teleport(context, id, "BONK_PASS");
        rng.set(0.0);
        move("WEST").andExpect(jsonPath("$.encounter").exists());

        start("{\"dungeon\": \"BONK_MINES\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No time for dungeons mid-fight. Such danger!"));
    }

    @Test
    void rejectsUnknownDungeonsAndSeedsOutOfRange() throws Exception {
        readyAtTheMines(id);

        start("{\"dungeon\": \"MUCH_HOLE\"}").andExpect(status().isNotFound());
        start("{\"dungeon\": \"BONK_MINES\", \"seed\": -1}").andExpect(status().isBadRequest());
        start("{\"dungeon\": \"BONK_MINES\", \"seed\": 1000000000}").andExpect(status().isBadRequest());
    }

    @Test
    void cheemsCannotWanderOffMidRunButCanLeave() throws Exception {
        readyAtTheMines(id);
        start("{\"dungeon\": \"BONK_MINES\"}").andExpect(status().isCreated());

        move("EAST")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Cheems is deep in Bonk Mines. Pick a room or leave the dungeon first."));

        mvc.perform(post("/api/characters/{id}/dungeon/abandon", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.run.status").value("ABANDONED"))
                .andExpect(jsonPath("$.log[0]").value("Cheems follows the lantern light back to Echo Cave."))
                .andExpect(jsonPath("$.run.layers[0][*].state", everyItem(is("LOCKED"))));

        mvc.perform(get("/api/characters/{id}/dungeon", id)).andExpect(status().isNotFound());
        move("EAST").andExpect(status().isOk());
    }

    @Test
    void runsFromAnOlderGeneratorCanOnlyBeAbandoned() throws Exception {
        readyAtTheMines(id);
        start("{\"dungeon\": \"BONK_MINES\"}").andExpect(status().isCreated());
        context.getBean(JdbcTemplate.class).update(
                "update dungeon_run set generator_version = 99 where character_id = ?", UUID.fromString(id));

        mvc.perform(get("/api/characters/{id}/dungeon", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("These tunnels have collapsed since your last visit. Abandon the run."));

        mvc.perform(post("/api/characters/{id}/dungeon/abandon", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.run.layers", hasSize(0)));
    }

    @Test
    void abandoningWithoutARunIsNotFound() throws Exception {
        mvc.perform(post("/api/characters/{id}/dungeon/abandon", id)).andExpect(status().isNotFound());
    }

    private void readyAtTheMines(String characterId) {
        TestPlayers.gainExperience(context, characterId, LEVEL_FOUR_EXP);
        TestPlayers.teleport(context, characterId, "ECHO_CAVE");
    }

    private ResultActions start(String body) throws Exception {
        return mvc.perform(post("/api/characters/{id}/dungeon", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions move(String direction) throws Exception {
        return mvc.perform(post("/api/characters/{id}/move", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"direction\": \"" + direction + "\"}"));
    }

    private static String layers(ResultActions result) throws Exception {
        Object layers = JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.layers");
        return layers.toString();
    }
}
