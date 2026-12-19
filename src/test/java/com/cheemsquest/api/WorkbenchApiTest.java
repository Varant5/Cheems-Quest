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

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class WorkbenchApiTest {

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

    private void give(String itemCode, int copies) {
        for (int i = 0; i < copies; i++) {
            TestPlayers.giveItem(context, id, itemCode);
        }
    }

    private ResultActions craft(String recipe, int quantity) throws Exception {
        return mvc.perform(post("/api/characters/{id}/workbench/craft", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": \"%s\", \"quantity\": %d}".formatted(recipe, quantity)));
    }

    private ResultActions inventoryAction(String itemCode, String action) throws Exception {
        String body = mvc.perform(get("/api/characters/{id}/inventory", id)).andReturn().getResponse().getContentAsString();
        String itemId = JsonPath.<List<String>>read(body, "$.items[?(@.code == '%s')].id".formatted(itemCode)).getFirst();
        return mvc.perform(post("/api/characters/{id}/inventory/{item}/{action}", id, itemId, action));
    }

    @Test
    void doghouseHasAWorkbenchWithRecipesInOrder() throws Exception {
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.location.workbench").value(true));

        mvc.perform(get("/api/characters/{id}/workbench", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("Cheems' Doghouse"))
                .andExpect(jsonPath("$.recipes[*].code").value(contains(
                        "SPIKY_STICK", "FLUFFY_STICK", "SUCH_WOW_NECKLACE", "MANA_CRYSTAL_AMULET", "MUCH_WOW_GRIMOIRE",
                        "MUCH_SNEAK_STILETTO", "LEGENDARY_BONK", "RING_OF_FOUR_ELEMENTS")))
                .andExpect(jsonPath("$.recipes[6].ingredients[*].code").value(contains(
                        "GOLDEN_PICKAXE", "HOME_RUN_BALL", "RED_CRYSTAL")))
                .andExpect(jsonPath("$.recipes[1].name").value("Fluffy Stick"))
                .andExpect(jsonPath("$.recipes[1].slot").value("WEAPON"))
                .andExpect(jsonPath("$.recipes[1].bonus.maxHp").value(10))
                .andExpect(jsonPath("$.recipes[1].ingredients[*].code").value(contains("DOGE_FUR", "VERY_STICK")))
                .andExpect(jsonPath("$.recipes[1].ingredients[0].required").value(3))
                .andExpect(jsonPath("$.recipes[2].rarity").value("LEGENDARY"))
                .andExpect(jsonPath("$.recipes[2].ingredients[*].code").value(containsInAnyOrder(
                        "RED_CRYSTAL", "BLUE_CRYSTAL", "GREEN_CRYSTAL", "GOLDEN_PENDANT")));
    }

    @Test
    void equippedItemsAreNotIngredients() throws Exception {
        give("SPIKY_COLLAR", 1);

        mvc.perform(get("/api/characters/{id}/workbench", id))
                .andExpect(jsonPath("$.recipes[0].ingredients[0].owned").value(0))
                .andExpect(jsonPath("$.recipes[0].craftable").value(0));
        craft("SPIKY_STICK", 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Not enough materials for Spiky Stick. Needs Very Stick + Spiky Collar."));
    }

    @Test
    void craftingConsumesIngredientsAndGrantsTheItem() throws Exception {
        give("VERY_STICK", 1);
        give("SPIKY_COLLAR", 1);

        craft("SPIKY_STICK", 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log").value(contains("Crafted Spiky Stick (RARE)! Such craft.")))
                .andExpect(jsonPath("$.workbench.recipes[0].craftable").value(0));

        mvc.perform(get("/api/characters/{id}/inventory", id))
                .andExpect(jsonPath("$.items[*].code").value(containsInAnyOrder("VERY_STICK", "SPIKY_STICK")))
                .andExpect(jsonPath("$.items[?(@.code == 'VERY_STICK')].equipped").value(contains(true)));
    }

    @Test
    void ancientPagesBecomeAManaCrystalAmulet() throws Exception {
        give("ANCIENT_PAGE", 3);
        give("BLUE_CRYSTAL", 1);
        give("RED_CRYSTAL", 1);

        craft("MANA_CRYSTAL_AMULET", 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log").value(contains("Crafted Mana Crystal Amulet (EPIC)! Such craft.")));

        mvc.perform(get("/api/characters/{id}/inventory", id))
                .andExpect(jsonPath("$.items[*].code").value(containsInAnyOrder("VERY_STICK", "MANA_CRYSTAL_AMULET")));
    }

    @Test
    void lichPhylacteryTurnsTheGalaxyStaffLegendary() throws Exception {
        give("GALAXY_STAFF", 1);
        give("LICH_PHYLACTERY", 1);
        give("ANCIENT_PAGE", 5);

        craft("MUCH_WOW_GRIMOIRE", 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log").value(contains("Crafted Much Wow Grimoire (LEGENDARY)! Such craft.")));

        mvc.perform(get("/api/characters/{id}/inventory", id))
                .andExpect(jsonPath("$.items[*].code").value(containsInAnyOrder("VERY_STICK", "MUCH_WOW_GRIMOIRE")))
                .andExpect(jsonPath("$.items[?(@.code == 'MUCH_WOW_GRIMOIRE')].requiredClass").value(contains("MAGE")));
    }

    @Test
    void craftingSeveralCopiesNeedsEnoughForAll() throws Exception {
        give("VERY_STICK", 2);
        give("DOGE_FUR", 7);

        mvc.perform(get("/api/characters/{id}/workbench", id))
                .andExpect(jsonPath("$.recipes[1].ingredients[0].owned").value(7))
                .andExpect(jsonPath("$.recipes[1].craftable").value(2));
        craft("FLUFFY_STICK", 3)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Materials for 2 Fluffy Stick, not 3. Much math."));

        craft("FLUFFY_STICK", 2)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log.length()").value(2))
                .andExpect(jsonPath("$.workbench.recipes[1].ingredients[0].owned").value(1));
        mvc.perform(get("/api/characters/{id}/inventory", id))
                .andExpect(jsonPath("$.items[?(@.code == 'FLUFFY_STICK')].quantity").value(contains(2)))
                .andExpect(jsonPath("$.items[?(@.code == 'DOGE_FUR')].quantity").value(contains(1)));
    }

    @Test
    void crystalsAndThePendantMakeTheLegendaryNecklace() throws Exception {
        give("RED_CRYSTAL", 1);
        give("BLUE_CRYSTAL", 1);
        give("GREEN_CRYSTAL", 1);
        give("GOLDEN_PENDANT", 1);

        craft("SUCH_WOW_NECKLACE", 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log").value(contains("Crafted Such Wow Necklace (LEGENDARY)! Such craft.")));

        inventoryAction("SUCH_WOW_NECKLACE", "equip")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].code", not(hasItem("RED_CRYSTAL"))))
                .andExpect(jsonPath("$.items[?(@.code == 'SUCH_WOW_NECKLACE')].equipped").value(contains(true)));
    }

    @Test
    void unknownRecipesAreNotFound() throws Exception {
        craft("LEGENDARY_BONE", 1).andExpect(status().isNotFound());
        craft("SPIKY_STICK", 0).andExpect(status().isBadRequest());
    }

    @Test
    void otherLocationsHaveNoWorkbench() throws Exception {
        mvc.perform(post("/api/characters/{id}/move", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"direction": "EAST"}
                """)).andExpect(status().isOk());

        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.location.workbench").value(false));
        mvc.perform(get("/api/characters/{id}/workbench", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No workbench in Karen's Basement. Such empty."));
        craft("SPIKY_STICK", 1).andExpect(status().isConflict());
    }
}
