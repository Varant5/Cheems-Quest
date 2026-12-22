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
class HealerApiTest {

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
    void monksNookIsSafeButDoesNotHealForFree() throws Exception {
        TestPlayers.teleport(context, id, "READING_ROOM");
        TestPlayers.update(context, id, character -> character.updateHp(10));

        mvc.perform(post("/api/characters/{id}/move", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\": \"SOUTH\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("You enter Monk's Nook."))
                .andExpect(jsonPath("$.hp").value(10))
                .andExpect(jsonPath("$.encounter").doesNotExist())
                .andExpect(jsonPath("$.location.healPricePerHp").value(2))
                .andExpect(jsonPath("$.location.features[*].feature").value(contains("SHOP", "HEALER")));
    }

    @Test
    void healingCostsGoldPerHp() throws Exception {
        atTheMonkWith(10, 500);

        heal()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.healed").value(maxHp() - 10))
                .andExpect(jsonPath("$.cost").value(2 * (maxHp() - 10)))
                .andExpect(jsonPath("$.hp").value(maxHp()))
                .andExpect(jsonPath("$.gold").value(500 - 2 * (maxHp() - 10)))
                .andExpect(jsonPath("$.message").value(
                        "The monk pours a cup of calm tea. +" + (maxHp() - 10) + " HP for "
                                + 2 * (maxHp() - 10) + " gold. Much peace."));
    }

    @Test
    void healsOnlyWhatTheGoldCovers() throws Exception {
        atTheMonkWith(10, 9);

        heal()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.healed").value(4))
                .andExpect(jsonPath("$.cost").value(8))
                .andExpect(jsonPath("$.hp").value(14))
                .andExpect(jsonPath("$.gold").value(1))
                .andExpect(jsonPath("$.message").value(
                        "The monk pours half a cup. +4 HP for 8 gold. Come back with more gold."));
    }

    @Test
    void refusesWithoutGoldForOneHp() throws Exception {
        atTheMonkWith(10, 1);

        heal()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Healing costs 2 gold per HP, have 1. Much poor."));
    }

    @Test
    void refusesAtFullHp() throws Exception {
        TestPlayers.teleport(context, id, "MONKS_NOOK");

        heal()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cheems is already at full HP. Such healthy."));
    }

    @Test
    void noHealerAtHome() throws Exception {
        heal()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No healer in Cheems' Doghouse. Much ouch."));
    }

    @Test
    void cannotHealAnotherPlayersCharacter() throws Exception {
        TestPlayers.newPlayer(context).perform(post("/api/characters/{id}/heal", id))
                .andExpect(status().isForbidden());
    }

    private void atTheMonkWith(int hp, int gold) {
        TestPlayers.teleport(context, id, "MONKS_NOOK");
        TestPlayers.update(context, id, character -> {
            character.updateHp(hp);
            character.addGold(gold);
        });
    }

    private int maxHp() throws Exception {
        String body = mvc.perform(get("/api/characters/{id}", id)).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.maxHp");
    }

    private ResultActions heal() throws Exception {
        return mvc.perform(post("/api/characters/{id}/heal", id));
    }
}
