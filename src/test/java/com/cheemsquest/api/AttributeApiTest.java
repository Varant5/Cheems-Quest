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
class AttributeApiTest {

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

    private ResultActions allocate(String body) throws Exception {
        return mvc.perform(post("/api/characters/{id}/attributes/allocate", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void freshCharacterHasStartingAttributesAndNoPoints() throws Exception {
        mvc.perform(get("/api/characters/{id}/attributes", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hp").value(60))
                .andExpect(jsonPath("$.maxHp").value(60))
                .andExpect(jsonPath("$.stats.attributes.strength").value(5))
                .andExpect(jsonPath("$.stats.attributes.agility").value(3))
                .andExpect(jsonPath("$.stats.attributes.intelligence").value(1))
                .andExpect(jsonPath("$.stats.attributes.vitality").value(5))
                .andExpect(jsonPath("$.stats.attributes.luck").value(2))
                .andExpect(jsonPath("$.stats.attributePoints").value(0));
    }

    @Test
    void levelUpPointsRaiseAttributesAndVitalityHeals() throws Exception {
        TestPlayers.gainExperience(context, id, 50);

        allocate("""
                {"strength": 1, "vitality": 1}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stats.attributes.strength").value(6))
                .andExpect(jsonPath("$.stats.attributes.vitality").value(6))
                .andExpect(jsonPath("$.stats.attributePoints").value(0))
                .andExpect(jsonPath("$.stats.physicalAttack").value(14))
                .andExpect(jsonPath("$.stats.physicalDefense").value(2))
                .andExpect(jsonPath("$.maxHp").value(66))
                .andExpect(jsonPath("$.hp").value(66));

        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.stats.attributes.strength").value(6))
                .andExpect(jsonPath("$.maxHp").value(66));
    }

    @Test
    void cannotAllocateMorePointsThanEarned() throws Exception {
        TestPlayers.gainExperience(context, id, 50);

        allocate("""
                {"luck": 3}
                """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Not enough attribute points: need 3, have 2. Bonk more, level up."));
        mvc.perform(get("/api/characters/{id}/attributes", id))
                .andExpect(jsonPath("$.stats.attributes.luck").value(2))
                .andExpect(jsonPath("$.stats.attributePoints").value(2));
    }

    @Test
    void rejectsEmptyOrNegativeAllocations() throws Exception {
        allocate("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.notEmpty").value("allocate at least one point"));
        allocate("""
                {"strength": -1, "agility": 2}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.strength").exists());
    }

    @Test
    void cannotTrainMidFight() throws Exception {
        TestPlayers.gainExperience(context, id, 50);
        rng.set(0.5);
        mvc.perform(post("/api/characters/{id}/move", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\": \"EAST\"}"))
                .andExpect(jsonPath("$.encounter.status").value("PLAYER_TURN"));

        allocate("""
                {"strength": 1}
                """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No time to train mid-fight. Such danger!"));
    }
}
