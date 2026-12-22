package com.cheemsquest.api;

import com.cheemsquest.TestRandomConfiguration;
import com.cheemsquest.TestRandomConfiguration.SettableRandom;
import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.engine.combat.BattleStatus;
import com.cheemsquest.persistence.EncounterRepository;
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

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class HeadLibrarianApiTest {

    private static final String CLOSED =
            "Head Librarian slams the big book shut. LIBRARY IS CLOSED! Books start flying.";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SettableRandom rng;

    @Autowired
    private EncounterRepository encounters;

    @Autowired
    private TransactionTemplate transaction;

    private MockMvc mvc;

    private String id;

    @BeforeEach
    void walkIntoTheReadingRoom() throws Exception {
        rng.reset();
        mvc = TestPlayers.newPlayer(context);
        id = TestPlayers.createCharacter(mvc);
        TestPlayers.gainExperience(context, id, 1050);
        TestPlayers.teleport(context, id, "ENDLESS_STACKS");
        rng.set(0.5);
        move("EAST")
                .andExpect(jsonPath("$.encounter.enemies.length()").value(1))
                .andExpect(jsonPath("$.encounter.enemies[0].code").value("HEAD_LIBRARIAN"));
        rng.set(0.2);
    }

    @Test
    void readsQuietlyAboveHalfHp() throws Exception {
        bonk().andExpect(jsonPath("$.log", not(hasItem(CLOSED))))
                .andExpect(jsonPath("$.encounter.enemies[0].phase").value(1));
    }

    @Test
    void closesTheLibraryBelowHalfHp() throws Exception {
        setBossHp(180);

        bonk().andExpect(jsonPath("$.log", hasItem(CLOSED)))
                .andExpect(jsonPath("$.encounter.enemies[0].phase").value(2));
    }

    @Test
    void overdueUnlocksAfterTheLostPages() throws Exception {
        TestPlayers.visit(context, id, "WOWBRARY_HALL");
        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'LOST_PAGES')].status").value("LOCKED"))
                .andExpect(jsonPath("$[?(@.code == 'OVERDUE')].status").value("LOCKED"));

        TestPlayers.completeQuest(context, id, "PIXIE_PAPERWORK");
        TestPlayers.completeQuest(context, id, "LOST_PAGES");

        mvc.perform(get("/api/characters/{id}/quests", id))
                .andExpect(jsonPath("$[?(@.code == 'OVERDUE')].status").value("AVAILABLE"))
                .andExpect(jsonPath("$[?(@.code == 'OVERDUE')].target").value("Head Librarian"))
                .andExpect(jsonPath("$[?(@.code == 'OVERDUE')].rewardItem").value("Mana Crystal Amulet"));
    }

    private ResultActions move(String direction) throws Exception {
        return mvc.perform(post("/api/characters/{id}/move", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"direction\": \"" + direction + "\"}"));
    }

    private ResultActions bonk() throws Exception {
        return mvc.perform(post("/api/characters/{id}/encounter/action", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"skill\": \"BONK\"}"));
    }

    private void setBossHp(int hp) {
        transaction.executeWithoutResult(status -> encounters
                .findByCharacterIdAndStatus(UUID.fromString(id), BattleStatus.PLAYER_TURN).orElseThrow()
                .updateEnemyHp(0, hp));
    }
}
