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

    private ResultActions reset() throws Exception {
        return mvc.perform(post("/api/characters/{id}/attributes/reset", id));
    }

    private void trainVitality(int gold) throws Exception {
        TestPlayers.gainExperience(context, id, 150);
        allocate("""
                {"vitality": 4}
                """).andExpect(status().isOk());
        TestPlayers.update(context, id, cheems -> cheems.addGold(gold));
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
                .andExpect(jsonPath("$.stats.attributePoints").value(0))
                .andExpect(jsonPath("$.resetCost").value(0))
                .andExpect(jsonPath("$.resetHere").value(true));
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
                .andExpect(jsonPath("$.baseAttributes.strength").value(6))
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
    void baseAttributesLeaveOutTalentBonuses() throws Exception {
        TestPlayers.grantTalents(context, id, Talent.BUFF_PAWS);

        mvc.perform(get("/api/characters/{id}/attributes", id))
                .andExpect(jsonPath("$.baseAttributes.strength").value(5))
                .andExpect(jsonPath("$.stats.attributes.strength").value(6));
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

    @Test
    void resetInTheDoghouseRefundsPointsForGoldAndCapsHp() throws Exception {
        trainVitality(85);
        mvc.perform(get("/api/characters/{id}/attributes", id))
                .andExpect(jsonPath("$.maxHp").value(84))
                .andExpect(jsonPath("$.hp").value(84))
                .andExpect(jsonPath("$.resetCost").value(80));

        reset()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stats.attributes.vitality").value(5))
                .andExpect(jsonPath("$.stats.attributePoints").value(4))
                .andExpect(jsonPath("$.resetCost").value(0))
                .andExpect(jsonPath("$.maxHp").value(60))
                .andExpect(jsonPath("$.hp").value(60));
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.gold").value(5));
    }

    @Test
    void resetOnlyWorksInASafehouse() throws Exception {
        trainVitality(80);
        rng.set(0.99);
        mvc.perform(post("/api/characters/{id}/move", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\": \"NORTH\"}"))
                .andExpect(jsonPath("$.encounter").doesNotExist());
        mvc.perform(get("/api/characters/{id}/attributes", id))
                .andExpect(jsonPath("$.resetHere").value(false));

        reset()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Only a safehouse is cozy enough to forget workouts. Find one first."));
    }

    @Test
    void resetNeedsAllocatedPointsAndEnoughGold() throws Exception {
        reset()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No attribute points to take back. Such untrained."));

        trainVitality(79);

        reset()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Untraining costs 80 gold. Much poor."));
    }

    @Test
    void cannotResetMidFight() throws Exception {
        trainVitality(80);
        rng.set(0.5);
        mvc.perform(post("/api/characters/{id}/move", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\": \"EAST\"}"))
                .andExpect(jsonPath("$.encounter.status").value("PLAYER_TURN"));

        reset()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No time to unlearn workouts mid-fight. Such danger!"));
    }
}
