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

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class PotionApiTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SettableRandom rng;

    @Autowired
    private JdbcTemplate jdbc;

    private MockMvc mvc;

    @BeforeEach
    void newPlayer() throws Exception {
        rng.reset();
        mvc = TestPlayers.newPlayer(context);
    }

    private String fighter(String characterClass) throws Exception {
        String id = TestPlayers.createCharacter(mvc, "Cheems", characterClass);
        TestPlayers.startFight(context, id, "KAREN_DOGE");
        return id;
    }

    private void spend(String id, int resource) {
        jdbc.update("update encounter set player_resource = ? where character_id = ?", resource, UUID.fromString(id));
    }

    private ResultActions drink(String id, String itemCode) throws Exception {
        return mvc.perform(post("/api/characters/{id}/encounter/action", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\": \"" + itemCode + "\"}"));
    }

    @Test
    void energyBoneRefillsAWarriorsStaminaAndTakesTheTurn() throws Exception {
        String id = fighter("WARRIOR");
        TestPlayers.giveItem(context, id, "ENERGY_BONE");
        spend(id, 20);
        rng.set(0.5);

        drink(id, "ENERGY_BONE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log[0]").value("Cheems uses Energy Bone!"))
                .andExpect(jsonPath("$.log[1]").value("Cheems restores 40 Stamina. Much refresh."))
                .andExpect(jsonPath("$.events[1].type").value("RESTORE"))
                .andExpect(jsonPath("$.events[1].amount").value(40))
                .andExpect(jsonPath("$.encounter.resource.current").value(75));

        mvc.perform(get("/api/characters/{id}/inventory", id))
                .andExpect(jsonPath("$.items[*].code", not(hasItem("ENERGY_BONE"))));
    }

    @Test
    void galaxyBrainJuiceFillsAWizardsMana() throws Exception {
        String id = fighter("MAGE");
        TestPlayers.giveItem(context, id, "GALAXY_BRAIN_JUICE");
        spend(id, 10);
        rng.set(0.5);

        drink(id, "GALAXY_BRAIN_JUICE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log[1]").value("Cheems restores 90 Mana. Much refresh."))
                .andExpect(jsonPath("$.encounter.resource.current").value(100));
    }

    @Test
    void aWarriorCannotDrinkMana() throws Exception {
        String id = fighter("WARRIOR");
        TestPlayers.giveItem(context, id, "BORK_SODA");
        spend(id, 20);

        drink(id, "BORK_SODA")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cheems runs on stamina, not mana. Much wrong drink."));
    }

    @Test
    void fullStaminaSavesThePotion() throws Exception {
        String id = fighter("ROGUE");
        TestPlayers.giveItem(context, id, "ENERGY_BONE");

        drink(id, "ENERGY_BONE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Already full of stamina. Save the Energy Bone for later."));
    }

    @Test
    void potionsOnlyWorkInAFight() throws Exception {
        String id = TestPlayers.createCharacter(mvc, "Cheems", "MAGE");
        TestPlayers.giveItem(context, id, "BORK_SODA");
        List<String> slots = JsonPath.read(mvc.perform(get("/api/characters/{id}/inventory", id))
                .andReturn().getResponse().getContentAsString(), "$.items[?(@.code == 'BORK_SODA')].id");
        String slot = slots.getFirst();

        mvc.perform(post("/api/characters/{id}/inventory/{slot}/use", id, slot))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Blue Bork Soda only works in a fight. Mana and stamina refill "
                        + "on their own between fights."));
    }

    @Test
    void shopsSellPotionsAndTheMonkOpensAStall() throws Exception {
        String id = TestPlayers.createCharacter(mvc);

        mvc.perform(get("/api/characters/{id}/shop", id))
                .andExpect(jsonPath("$.offers[*].code", hasItems("CHEEMSBURGER", "BORK_SODA", "ENERGY_BONE")))
                .andExpect(jsonPath("$.offers[?(@.code == 'ENERGY_BONE')].effect").value("RESTORE_STAMINA"));

        TestPlayers.teleport(context, id, "MONKS_NOOK");
        mvc.perform(get("/api/characters/{id}/shop", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keeper.name").value("Monk Doge"))
                .andExpect(jsonPath("$.offers[*].code",
                        hasItems("DOUBLE_CHEEMSBURGER", "BORK_SODA", "GALAXY_BRAIN_JUICE")));

        TestPlayers.teleport(context, id, "VILLAGE_SQUARE");
        mvc.perform(get("/api/characters/{id}/shop", id))
                .andExpect(jsonPath("$.offers[*].code", hasItems("FEAST_PLATTER", "ZOOMIES_DRINK")));
    }

    @Test
    void classesTellWhatTheyRunOn() throws Exception {
        mvc.perform(get("/api/classes"))
                .andExpect(jsonPath("$[?(@.code == 'MAGE')].resource").value("MANA"))
                .andExpect(jsonPath("$[?(@.code == 'ROGUE')].resource").value("STAMINA"));
    }
}
