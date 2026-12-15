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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class ExitGateApiTest {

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

    private ResultActions move(String direction) throws Exception {
        return mvc.perform(post("/api/characters/{id}/move", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"direction\": \"" + direction + "\"}"));
    }

    @Test
    void towerIsClosedToLowLevelCheems() throws Exception {
        move("NORTH");

        move("NORTH")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Such gate. To enter Buff Doge Tower you need level 3."));

        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.location.code").value("WOW_FOREST"));
    }

    @Test
    void exitsHideUnvisitedPlacesAndShowUnmetGates() throws Exception {
        move("NORTH")
                .andExpect(jsonPath("$.location.exits[0].direction").value("NORTH"))
                .andExpect(jsonPath("$.location.exits[0].target").doesNotExist())
                .andExpect(jsonPath("$.location.exits[0].name").value("???"))
                .andExpect(jsonPath("$.location.exits[0].discovered").value(false))
                .andExpect(jsonPath("$.location.exits[0].requirements[0]").value("level 3"))
                .andExpect(jsonPath("$.location.exits[1].direction").value("SOUTH"))
                .andExpect(jsonPath("$.location.exits[1].target").value("CHEEMS_DOGHOUSE"))
                .andExpect(jsonPath("$.location.exits[1].name").value("Cheems' Doghouse"))
                .andExpect(jsonPath("$.location.exits[1].discovered").value(true))
                .andExpect(jsonPath("$.location.exits[1].requirements").isEmpty());
    }

    @Test
    void gateRequirementDisappearsOnceMet() throws Exception {
        TestPlayers.gainExperience(context, id, 150);

        move("NORTH")
                .andExpect(jsonPath("$.location.exits[0].requirements").isEmpty());
    }

    @Test
    void towerOpensAtLevelThree() throws Exception {
        TestPlayers.gainExperience(context, id, 150);
        move("NORTH");

        move("NORTH")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.code").value("BUFF_DOGE_RECEPTION"));
    }

    @Test
    void bonkMountainsOpenAfterLegDay() throws Exception {
        walkToTheSwamp();

        move("WEST")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Such gate. To enter Bonk Pass you need quest Never Skip Leg Day."));

        TestPlayers.completeQuest(context, id, "LEG_DAY");
        move("WEST")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.code").value("BONK_PASS"));
    }

    @Test
    void echoCaveNeedsAHeadlamp() throws Exception {
        TestPlayers.completeQuest(context, id, "LEG_DAY");
        walkToTheSwamp();
        move("WEST");

        move("WEST")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Such gate. To enter Echo Cave you need Headlamp Hat."));

        TestPlayers.giveItem(context, id, "HEADLAMP_HAT");
        move("WEST")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.code").value("ECHO_CAVE"));
    }

    @Test
    void bonkPeakNeedsLevelFive() throws Exception {
        TestPlayers.completeQuest(context, id, "LEG_DAY");
        walkToTheSwamp();
        move("WEST");

        move("NORTH")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Such gate. To enter Bonk Peak you need level 5."));
    }

    @Test
    void mossyGladeNeedsLevelSixAndLegDay() throws Exception {
        TestPlayers.teleport(context, id, "BUFF_DOGE_RECEPTION");

        move("NORTH")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Such gate. To enter Much Mossy Glade you need level 6, quest Never Skip Leg Day."));

        TestPlayers.gainExperience(context, id, 750);
        TestPlayers.completeQuest(context, id, "LEG_DAY");
        move("NORTH")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.code").value("MOSSY_GLADE"));
    }

    @Test
    void wowbraryNeedsALibraryCard() throws Exception {
        TestPlayers.teleport(context, id, "MOSSY_GLADE");

        move("EAST")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Such gate. To enter Wowbrary Hall you need Library Card."));

        TestPlayers.giveItem(context, id, "LIBRARY_CARD");
        move("EAST")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.code").value("WOWBRARY_HALL"));
    }

    @Test
    void villageNeedsLevelEight() throws Exception {
        TestPlayers.teleport(context, id, "SHADY_PATH");

        move("WEST")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Such gate. To enter Village Gate you need level 8."));

        TestPlayers.gainExperience(context, id, 1400);
        move("WEST")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.code").value("VILLAGE_GATE"));
    }

    @Test
    void readingRoomNeedsLevelSeven() throws Exception {
        TestPlayers.teleport(context, id, "ENDLESS_STACKS");

        move("EAST")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Such gate. To enter Much Reading Room you need level 7."));
    }

    @Test
    void forbiddenSectionOpensAfterOverdue() throws Exception {
        TestPlayers.teleport(context, id, "READING_ROOM");

        move("NORTH")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Such gate. To enter Forbidden Section you need quest Very Overdue."));

        TestPlayers.completeQuest(context, id, "OVERDUE");
        move("NORTH")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.code").value("FORBIDDEN_SECTION"))
                .andExpect(jsonPath("$.location.features[0].feature").value("DUNGEON"));
    }

    private void walkToTheSwamp() throws Exception {
        move("NORTH").andExpect(status().isOk());
        move("WEST").andExpect(jsonPath("$.location.code").value("SOGGY_GROVE"));
        move("WEST").andExpect(jsonPath("$.location.code").value("MUCH_SWAMP"));
    }
}
