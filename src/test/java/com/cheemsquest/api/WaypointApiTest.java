package com.cheemsquest.api;

import com.cheemsquest.TestRandomConfiguration;
import com.cheemsquest.TestRandomConfiguration.SettableRandom;
import com.cheemsquest.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class WaypointApiTest {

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

    private ResultActions travel(String destination) throws Exception {
        return mvc.perform(post("/api/characters/{id}/travel", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"destination\": \"" + destination + "\"}"));
    }

    @Test
    void theDoghouseIsASafehouseWithAWaypoint() throws Exception {
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.location.safehouse").value(true));
        mvc.perform(get("/api/characters/{id}/map", id))
                .andExpect(jsonPath("$.locations[?(@.code == 'CHEEMS_DOGHOUSE')].waypoint", contains(true)))
                .andExpect(jsonPath("$.locations[?(@.code == 'WOW_FOREST')].waypoint", contains(false)));
    }

    @Test
    void waypointsLinkVisitedSafehousesWithoutFights() throws Exception {
        TestPlayers.teleport(context, id, "VILLAGE_SQUARE");
        TestPlayers.teleport(context, id, "CHEEMS_DOGHOUSE");
        rng.set(0.0);

        travel("VILLAGE_SQUARE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("You take the waypoint to Much Market Square. Much fast."))
                .andExpect(jsonPath("$.location.code").value("VILLAGE_SQUARE"))
                .andExpect(jsonPath("$.encounter").doesNotExist());

        travel("CHEEMS_DOGHOUSE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.code").value("CHEEMS_DOGHOUSE"));
    }

    @Test
    void travellingHomeStillGivesANap() throws Exception {
        TestPlayers.teleport(context, id, "VILLAGE_SQUARE");
        TestPlayers.update(context, id, cheems -> cheems.updateHp(5));

        travel("CHEEMS_DOGHOUSE")
                .andExpect(jsonPath("$.message")
                        .value("You take the waypoint to Cheems' Doghouse. Much fast. Much nap. HP fully restored."))
                .andExpect(jsonPath("$.hp").value(60));
    }

    @Test
    void unknownSafehousesCannotBeReached() throws Exception {
        travel("VILLAGE_SQUARE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cheems has never found that place. Much explore first."));
        travel("NARNIA").andExpect(status().isNotFound());
        travel(" ").andExpect(status().isBadRequest());
    }

    @Test
    void onlySafehousesHaveWaypoints() throws Exception {
        TestPlayers.teleport(context, id, "WOW_FOREST");

        travel("CHEEMS_DOGHOUSE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Waypoints only link safehouses, and Wow Forest is not one. Much walk."));

        TestPlayers.teleport(context, id, "CHEEMS_DOGHOUSE");
        travel("WOW_FOREST")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Wow Forest has no waypoint. Much walk."));
        travel("CHEEMS_DOGHOUSE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cheems is already in Cheems' Doghouse. Such travel."));
    }

    @Test
    void noTravellingMidFight() throws Exception {
        TestPlayers.teleport(context, id, "VILLAGE_SQUARE");
        TestPlayers.teleport(context, id, "CHEEMS_DOGHOUSE");
        TestPlayers.startFight(context, id, "KAREN_DOGE");

        travel("VILLAGE_SQUARE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("You can't run from Wild Karen Doge. Fight!"));
    }

    @Test
    void attributesAndTalentsCanBeResetInAnySafehouse() throws Exception {
        TestPlayers.teleport(context, id, "VILLAGE_SQUARE");

        mvc.perform(get("/api/characters/{id}/attributes", id)).andExpect(jsonPath("$.resetHere").value(true));
        mvc.perform(get("/api/characters/{id}/skill-tree", id)).andExpect(jsonPath("$.resetHere").value(true));

        TestPlayers.teleport(context, id, "VILLAGE_ALLEY");
        mvc.perform(get("/api/characters/{id}/attributes", id)).andExpect(jsonPath("$.resetHere").value(false));
    }
}
