package com.cheemsquest.api;

import com.cheemsquest.TestRandomConfiguration;
import com.cheemsquest.TestRandomConfiguration.SettableRandom;
import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.engine.skilltree.Talent;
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
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class QuestApiTest {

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
    void listsAvailableQuest() throws Exception {
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].status").value("AVAILABLE"))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].objectiveType").value("DEFEAT_ENEMY"))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].target").value("Wild Karen Doge"))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].progress").value(0))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].requiredAmount").value(3))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].rewardExp").value(60))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].rewardItem").value("Stonks Helmet"));
    }

    @Test
    void followUpQuestIsLockedUntilItsPrerequisiteIsDone() throws Exception {
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].requires", contains(nullValue())))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].status").value("LOCKED"))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].requires").value("Karen Problems"))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].target").value("Buff Doge"));
    }

    @Test
    void lockedQuestCannotBeAccepted() throws Exception {
        mvc.perform(post("/api/characters/{id}/quests/{code}/accept", id, "YETI_HUNT"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Quest The Abominable Snow Doge is locked. Finish Never Skip Leg Day first. Such patience."));
    }

    @Test
    void npcQuestIsNotOnTheBoard() throws Exception {
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].giver").value("Owner Doge"))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].giverLocation").value("Tower Office"))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].requiredLevel").value(4))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].rewardGold").value(150))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].rewardItem").value("Gym Card"));

        mvc.perform(post("/api/characters/{id}/quests/{code}/accept", id, "LEG_DAY"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Quest Never Skip Leg Day is given by Owner Doge in Tower Office. Much talk first."));
    }

    @Test
    void listsVisitQuest() throws Exception {
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'MYSTERY_SMELL')].objectiveType").value("VISIT_LOCATION"))
                .andExpect(jsonPath("$[?(@.code == 'MYSTERY_SMELL')].target").value("Much Swamp"))
                .andExpect(jsonPath("$[?(@.code == 'MYSTERY_SMELL')].requiredAmount").value(1))
                .andExpect(jsonPath("$[?(@.code == 'MYSTERY_SMELL')].rewardItem").value("Cheemsburger"));
    }

    @Test
    void listsCollectQuest() throws Exception {
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'WIG_HUNT')].objectiveType").value("COLLECT_ITEM"))
                .andExpect(jsonPath("$[?(@.code == 'WIG_HUNT')].target").value("Karen's Wig"))
                .andExpect(jsonPath("$[?(@.code == 'WIG_HUNT')].requiredAmount").value(2))
                .andExpect(jsonPath("$[?(@.code == 'WIG_HUNT')].rewardItem").value("Spiky Collar"));
    }

    @Test
    void listsDungeonQuest() throws Exception {
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].objectiveType").value("CLEAR_DUNGEON"))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].target").value("Bonk Mines"))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].status").value("LOCKED"))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].requires").value("Never Skip Leg Day"))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].rewardItem").value("Lucky Dice"));
    }

    @Test
    void enteringTheTargetLocationCompletesVisitQuest() throws Exception {
        mvc.perform(post("/api/characters/{id}/quests/{code}/accept", id, "MYSTERY_SMELL"));

        move("NORTH").andExpect(jsonPath("$.log").isEmpty());
        move("WEST").andExpect(jsonPath("$.log").isEmpty());
        move("WEST")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log[0]").value("Quest progress: Much Mystery Smell 1/1."))
                .andExpect(jsonPath("$.log[1]").value("QUEST COMPLETE! Much Mystery Smell. Much hero. Very reward."))
                .andExpect(jsonPath("$.log[2]").value("Cheems gains 25 EXP."))
                .andExpect(jsonPath("$.log[3]").value("Cheems receives Cheemsburger (COMMON)."));

        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'MYSTERY_SMELL')].progress").value(1))
                .andExpect(jsonPath("$[?(@.code == 'MYSTERY_SMELL')].status").value("COMPLETED"));
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.experience").value(25));
    }

    @Test
    void visitingWithoutAcceptingDoesNothing() throws Exception {
        move("NORTH");
        move("WEST");
        move("WEST").andExpect(jsonPath("$.log").isEmpty());

        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'MYSTERY_SMELL')].status").value("AVAILABLE"));
    }

    private ResultActions move(String direction) throws Exception {
        return mvc.perform(post("/api/characters/{id}/move", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"direction\": \"" + direction + "\"}"));
    }

    @Test
    void acceptingMakesQuestActive() throws Exception {
        mvc.perform(post("/api/characters/{id}/quests/{code}/accept", id, "KAREN_PROBLEMS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].status").value("ACTIVE"));
    }

    @Test
    void cannotAcceptTwice() throws Exception {
        mvc.perform(post("/api/characters/{id}/quests/{code}/accept", id, "KAREN_PROBLEMS"));

        mvc.perform(post("/api/characters/{id}/quests/{code}/accept", id, "KAREN_PROBLEMS"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Quest Karen Problems was already accepted. Such eager."));
    }

    @Test
    void unknownQuestIs404() throws Exception {
        mvc.perform(post("/api/characters/{id}/quests/{code}/accept", id, "FIND_THE_CHEESEBURGER"))
                .andExpect(status().isNotFound());
    }

    @Test
    void killsCountThroughRealFights() throws Exception {
        TestPlayers.grantTalents(context, id, Talent.BITE);
        mvc.perform(post("/api/characters/{id}/quests/{code}/accept", id, "KAREN_PROBLEMS"));
        rng.set(0.5);
        mvc.perform(post("/api/characters/{id}/move", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"direction": "EAST"}
                """));
        for (String skill : new String[]{"BONK", "BONK", "BITE"}) {
            mvc.perform(post("/api/characters/{id}/encounter/action", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"skill\": \"" + skill + "\"}"));
        }

        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].progress").value(1))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].status").value("ACTIVE"));
    }
}
