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
class NpcApiTest {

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
        return mvc.perform(post("/api/characters/{id}/move", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"direction\": \"" + direction + "\"}"));
    }

    @Test
    void ownerSitsInTheOfficeScene() throws Exception {
        TestPlayers.teleport(context, id, "BUFF_DOGE_RECEPTION");

        move("EAST")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.npcs[0].code").value("OWNER"))
                .andExpect(jsonPath("$.location.npcs[0].name").value("Owner Doge"))
                .andExpect(jsonPath("$.location.npcs[0].position.x").value(50.0));
    }

    @Test
    void talkingAndAnsweringOverHttp() throws Exception {
        TestPlayers.teleport(context, id, "BUFF_DOGE_OFFICE");

        mvc.perform(post("/api/characters/{id}/npcs/{npc}/talk", id, "OWNER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.npc").value("OWNER"))
                .andExpect(jsonPath("$.node").value("OWNER_GREETING"))
                .andExpect(jsonPath("$.ended").value(false))
                .andExpect(jsonPath("$.choices[1].index").value(2))
                .andExpect(jsonPath("$.choices[1].text").value("Okay, goodbye."));

        mvc.perform(post("/api/characters/{id}/npcs/{npc}/answer", id, "OWNER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"node\": \"OWNER_GREETING\", \"choice\": 2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.node").value("OWNER_BYE"))
                .andExpect(jsonPath("$.line").value("Yeah, yeah. Bye."))
                .andExpect(jsonPath("$.ended").value(true));
    }

    @Test
    void ownerIsNotHomeEverywhere() throws Exception {
        mvc.perform(post("/api/characters/{id}/npcs/{npc}/talk", id, "OWNER"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Owner Doge is in Tower Office. Much far."));
        mvc.perform(post("/api/characters/{id}/npcs/{npc}/talk", id, "NOBODY"))
                .andExpect(status().isNotFound());
    }

    @Test
    void answerNeedsANodeAndAChoice() throws Exception {
        TestPlayers.teleport(context, id, "BUFF_DOGE_OFFICE");

        mvc.perform(post("/api/characters/{id}/npcs/{npc}/answer", id, "OWNER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"choice\": -1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void basementOpensWithTheQuestAndGymFloorsWithTheCard() throws Exception {
        TestPlayers.teleport(context, id, "BUFF_DOGE_RECEPTION");

        move("DOWN")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Such gate. To enter Tower Basement you need quest Never Skip Leg Day accepted."));
        move("UP")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Such gate. To enter Fitness Floor you need Gym Card."));

        TestPlayers.startQuest(context, id, "LEG_DAY");
        TestPlayers.giveItem(context, id, "GYM_CARD");
        move("UP").andExpect(status().isOk());
        move("DOWN").andExpect(status().isOk());
        move("DOWN")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.code").value("BUFF_DOGE_BASEMENT"));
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
    void hoodedDogeRecruitsOnlyFromLevelEight() throws Exception {
        TestPlayers.teleport(context, id, "VILLAGE_ALLEY");

        talk("HOODED_DOGE").andExpect(jsonPath("$.node").value("HOODED_GREETING"));
        answer("HOODED_DOGE", "HOODED_GREETING", 0)
                .andExpect(jsonPath("$.node").value("HOODED_WHO"))
                .andExpect(jsonPath("$.choices[0].index").value(0));
        answer("HOODED_DOGE", "HOODED_WHO", 0).andExpect(jsonPath("$.node").value("HOODED_NOT_READY"));

        TestPlayers.gainExperience(context, id, 1400);
        answer("HOODED_DOGE", "HOODED_WHO", 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.node").value("HOODED_OFFER"));
        talk("HOODED_DOGE")
                .andExpect(jsonPath("$.node").value("HOODED_CHECK_IN"))
                .andExpect(jsonPath("$.choices[0].text").value("Still looking."));
    }

    @Test
    void guildTokenOpensTheDenWhereTheGuildMasterHasWork() throws Exception {
        TestPlayers.teleport(context, id, "VILLAGE_ALLEY");

        move("DOWN")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Such gate. To enter Much Sneaky Den you need Guild Token."));

        TestPlayers.completeQuest(context, id, "SNEAKY_RECRUIT");
        TestPlayers.giveItem(context, id, "GUILD_TOKEN");
        move("DOWN")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.code").value("THIEVES_DEN"))
                .andExpect(jsonPath("$.location.npcs[0].code").value("GUILD_MASTER"));

        talk("GUILD_MASTER").andExpect(jsonPath("$.choices[0].text").value("Any work for me?"));
        answer("GUILD_MASTER", "GM_GREETING", 0).andExpect(jsonPath("$.node").value("GM_OFFER"));
        talk("GUILD_MASTER").andExpect(jsonPath("$.node").value("GM_CHECK_IN"));
    }

    @Test
    void guildMasterPlansTheHeistOnceTheWatchIsBusyAndCheemsIsLevelNine() throws Exception {
        TestPlayers.teleport(context, id, "THIEVES_DEN");
        TestPlayers.completeQuest(context, id, "SNEAKY_RECRUIT");
        TestPlayers.completeQuest(context, id, "WATCH_OUT");

        talk("GUILD_MASTER").andExpect(jsonPath("$.node").value("GM_REGULAR"));
        answer("GUILD_MASTER", "GM_REGULAR", 1).andExpect(jsonPath("$.node").value("GM_HEIST_NOT_YET"));

        TestPlayers.gainExperience(context, id, 1800);
        answer("GUILD_MASTER", "GM_REGULAR", 2)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.node").value("GM_HEIST_OFFER"));
        talk("GUILD_MASTER")
                .andExpect(jsonPath("$.node").value("GM_HEIST_CHECK_IN"))
                .andExpect(jsonPath("$.choices[0].text").value("Still sneaking."));
    }

    @Test
    void onlyTheDoghouseIsANapSpot() throws Exception {
        TestPlayers.update(context, id, cheems -> cheems.updateHp(5));
        TestPlayers.teleport(context, id, "BUFF_DOGE_RECEPTION");

        move("EAST").andExpect(jsonPath("$.message").value("You enter Tower Office."));
        mvc.perform(get("/api/characters/{id}", id)).andExpect(jsonPath("$.hp").value(5));
    }
}
