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
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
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
    void questsOfUnmetGiversStayHidden() throws Exception {
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[*].code", containsInAnyOrder("KAREN_PROBLEMS", "MYSTERY_SMELL")));

        TestPlayers.visit(context, id, "WOW_FOREST", "BUFF_DOGE_OFFICE");
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[*].code",
                        containsInAnyOrder("KAREN_PROBLEMS", "MYSTERY_SMELL", "WIG_HUNT", "LEG_DAY")));
    }

    @Test
    void takenQuestsStayInTheLogEvenFromUnvisitedGivers() throws Exception {
        TestPlayers.startQuest(context, id, "DEEP_DIG");

        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].status").value("ACTIVE"));
    }

    @Test
    void listsAvailableQuest() throws Exception {
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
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
        TestPlayers.visit(context, id, "BUFF_DOGE_OFFICE");
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].requires", contains(nullValue())))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].status").value("LOCKED"))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].requires").value("Karen Problems"))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].target").value("Buff Doge"));
    }

    @Test
    void lockedQuestIsNotOffered() throws Exception {
        TestPlayers.teleport(context, id, "HERMITS_HUT");

        talk("HERMIT_DOGE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.choices.length()").value(1))
                .andExpect(jsonPath("$.choices[0].text").value("Stay warm."));

        TestPlayers.completeQuest(context, id, "LEG_DAY");
        talk("HERMIT_DOGE").andExpect(jsonPath("$.choices[0].text").value("Who lives up on the peak?"));
    }

    @Test
    void everyQuestNamesItsGiver() throws Exception {
        TestPlayers.visit(context, id, "WOW_FOREST", "BUFF_DOGE_OFFICE", "HERMITS_HUT", "ECHO_CAVE", "MOSSY_GLADE",
                "WOWBRARY_HALL", "VILLAGE_ALLEY", "THIEVES_DEN");
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$.length()").value(13))
                .andExpect(jsonPath("$[?(@.giver == null)]").isEmpty())
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].giver").value("Neighbor Doge"))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].giverLocation").value("Cheems' Doghouse"))
                .andExpect(jsonPath("$[?(@.code == 'WIG_HUNT')].giver").value("Trench Coat Doge"))
                .andExpect(jsonPath("$[?(@.code == 'YETI_HUNT')].giver").value("Hermit Doge"))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].giver").value("Miner Doge"))
                .andExpect(jsonPath("$[?(@.code == 'PIXIE_PAPERWORK')].giverLocation").value("Much Mossy Glade"))
                .andExpect(jsonPath("$[?(@.code == 'FORBIDDEN_KNOWLEDGE')].giver").value("Librarian Doge"))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].giver").value("Owner Doge"))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].giverLocation").value("Tower Office"))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].requiredLevel").value(3))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].rewardGold").value(150))
                .andExpect(jsonPath("$[?(@.code == 'LEG_DAY')].rewardItem").value("Gym Card"));
    }

    @Test
    void questsCannotBeAcceptedOutOfThinAir() throws Exception {
        mvc.perform(post("/api/characters/{id}/quests/{code}/accept", id, "KAREN_PROBLEMS"))
                .andExpect(status().is4xxClientError());

        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].status").value("AVAILABLE"));
    }

    @Test
    void neighborShowsAMarkerWhileHeHasWork() throws Exception {
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.location.npcs[?(@.code == 'NEIGHBOR_DOGE')].questMarker").value("OFFER"));

        answer("NEIGHBOR_DOGE", "NEIGHBOR_GREETING", 1);
        answer("NEIGHBOR_DOGE", "NEIGHBOR_GREETING", 2);

        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.location.npcs[?(@.code == 'NEIGHBOR_DOGE')].questMarker", contains(nullValue())));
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
        TestPlayers.visit(context, id, "WOW_FOREST");
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'WIG_HUNT')].objectiveType").value("COLLECT_ITEM"))
                .andExpect(jsonPath("$[?(@.code == 'WIG_HUNT')].target").value("Karen's Wig"))
                .andExpect(jsonPath("$[?(@.code == 'WIG_HUNT')].requiredAmount").value(2))
                .andExpect(jsonPath("$[?(@.code == 'WIG_HUNT')].rewardItem").value("Spiky Collar"));
    }

    @Test
    void listsDungeonQuest() throws Exception {
        TestPlayers.visit(context, id, "ECHO_CAVE");
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].objectiveType").value("CLEAR_DUNGEON"))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].target").value("Bonk Mines"))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].status").value("LOCKED"))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].requires").value("Never Skip Leg Day"))
                .andExpect(jsonPath("$[?(@.code == 'DEEP_DIG')].rewardItem").value("Lucky Dice"));
    }

    @Test
    void enteringTheTargetLocationReadiesVisitQuestForTheNeighbor() throws Exception {
        answer("NEIGHBOR_DOGE", "NEIGHBOR_GREETING", 2)
                .andExpect(jsonPath("$.node").value("MYSTERY_SMELL.OFFER"))
                .andExpect(jsonPath("$.log[0]").value("Quest accepted: Much Mystery Smell. Much determination."));

        move("NORTH").andExpect(jsonPath("$.log").isEmpty());
        move("WEST").andExpect(jsonPath("$.log").isEmpty());
        move("WEST")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log[0]").value("Quest progress: Much Mystery Smell 1/1."))
                .andExpect(jsonPath("$.log[1]").value(
                        "Quest ready: Much Mystery Smell. Report back to Neighbor Doge in Cheems' Doghouse."));
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'MYSTERY_SMELL')].status").value("READY"));

        TestPlayers.teleport(context, id, "CHEEMS_DOGHOUSE");
        talk("NEIGHBOR_DOGE")
                .andExpect(jsonPath("$.choices[1].index").value(2))
                .andExpect(jsonPath("$.choices[1].text").value("Much Mystery Smell: done!"));
        answer("NEIGHBOR_DOGE", "NEIGHBOR_GREETING", 2)
                .andExpect(jsonPath("$.log[0]").value("QUEST COMPLETE! Much Mystery Smell. Much hero. Very reward."))
                .andExpect(jsonPath("$.log[1]").value("Cheems gains 25 EXP."))
                .andExpect(jsonPath("$.log[2]").value("Cheems receives Cheemsburger (COMMON)."));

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

    private ResultActions talk(String npc) throws Exception {
        return mvc.perform(post("/api/characters/{id}/npcs/{npc}/talk", id, npc));
    }

    private ResultActions answer(String npc, String node, int choice) throws Exception {
        return mvc.perform(post("/api/characters/{id}/npcs/{npc}/answer", id, npc)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"node\": \"" + node + "\", \"choice\": " + choice + "}"));
    }

    @Test
    void talkingToTheNeighborMakesQuestActive() throws Exception {
        talk("NEIGHBOR_DOGE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.choices[0].index").value(1))
                .andExpect(jsonPath("$.choices[0].text").value("Why so grumpy, neighbor?"))
                .andExpect(jsonPath("$.choices[1].text").value("What is that smell?"))
                .andExpect(jsonPath("$.choices[2].text").value("See you, neighbor."));

        answer("NEIGHBOR_DOGE", "NEIGHBOR_GREETING", 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ended").value(true))
                .andExpect(jsonPath("$.line").value(startsWith("Karens!")));

        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'KAREN_PROBLEMS')].status").value("ACTIVE"));
    }

    @Test
    void acceptedQuestIsNotOfferedAgain() throws Exception {
        answer("NEIGHBOR_DOGE", "NEIGHBOR_GREETING", 1);

        talk("NEIGHBOR_DOGE")
                .andExpect(jsonPath("$.choices[0].text").value("Still working on Karen Problems."))
                .andExpect(jsonPath("$.choices[1].text").value("What is that smell?"));
        answer("NEIGHBOR_DOGE", "NEIGHBOR_GREETING", 1)
                .andExpect(jsonPath("$.log").isEmpty())
                .andExpect(jsonPath("$.node").value("KAREN_PROBLEMS.IN_PROGRESS"));
    }

    @Test
    void killsCountThroughRealFights() throws Exception {
        TestPlayers.grantTalents(context, id, Talent.BITE);
        TestPlayers.startQuest(context, id, "KAREN_PROBLEMS");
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
