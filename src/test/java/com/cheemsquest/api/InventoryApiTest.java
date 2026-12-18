package com.cheemsquest.api;

import com.cheemsquest.TestRandomConfiguration;
import com.cheemsquest.TestRandomConfiguration.SettableRandom;
import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.Item;
import com.cheemsquest.persistence.ItemRepository;
import com.jayway.jsonpath.JsonPath;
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

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class InventoryApiTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SettableRandom rng;

    @Autowired
    private TransactionTemplate transaction;

    @Autowired
    private GameCharacterRepository characters;

    @Autowired
    private ItemRepository items;

    private MockMvc mvc;

    private String id;

    @BeforeEach
    void createCharacter() throws Exception {
        rng.reset();
        mvc = TestPlayers.newPlayer(context);
        id = TestPlayers.createCharacter(mvc);
    }

    private String stickId() throws Exception {
        String body = mvc.perform(get("/api/characters/{id}/inventory", id)).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.items[0].id");
    }

    private void give(String itemCode, int copies) {
        transaction.executeWithoutResult(status -> {
            GameCharacter character = characters.findById(UUID.fromString(id)).orElseThrow();
            Item item = items.findById(itemCode).orElseThrow();
            for (int i = 0; i < copies; i++) {
                character.addItem(item);
            }
        });
    }

    private ResultActions sell(String itemCode, int quantity) throws Exception {
        return mvc.perform(post("/api/characters/{id}/inventory/sell", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": \"%s\", \"quantity\": %d}".formatted(itemCode, quantity)));
    }

    private void startFight() throws Exception {
        rng.set(0.5);
        mvc.perform(post("/api/characters/{id}/move", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"direction": "EAST"}
                """));
    }

    @Test
    void newCharacterStartsWithVeryStickEquipped() throws Exception {
        mvc.perform(get("/api/characters/{id}/inventory", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].code").value("VERY_STICK"))
                .andExpect(jsonPath("$.items[0].slot").value("WEAPON"))
                .andExpect(jsonPath("$.items[0].rarity").value("COMMON"))
                .andExpect(jsonPath("$.items[0].bonus.physicalAttack").value(2))
                .andExpect(jsonPath("$.items[0].bonus.strength").value(0))
                .andExpect(jsonPath("$.items[0].equipped").value(true))
                .andExpect(jsonPath("$.items[0].quantity").value(1))
                .andExpect(jsonPath("$.items[0].sellValue").value(2))
                .andExpect(jsonPath("$.gold").value(0))
                .andExpect(jsonPath("$.stats.physicalAttack").value(12));

        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.stats.physicalAttack").value(12))
                .andExpect(jsonPath("$.gold").value(0));
    }

    @Test
    void unequipAndEquipChangeStats() throws Exception {
        String stick = stickId();

        mvc.perform(post("/api/characters/{id}/inventory/{item}/unequip", id, stick))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].equipped").value(false))
                .andExpect(jsonPath("$.stats.physicalAttack").value(10));

        mvc.perform(post("/api/characters/{id}/inventory/{item}/equip", id, stick))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stats.physicalAttack").value(12));
    }

    @Test
    void cannotChangeEquipmentDuringAFight() throws Exception {
        startFight();

        mvc.perform(post("/api/characters/{id}/inventory/{item}/unequip", id, stickId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No time to change outfits mid-fight. Such danger!"));
    }

    @Test
    void unknownItemIs404() throws Exception {
        mvc.perform(post("/api/characters/{id}/inventory/{item}/equip", id, UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void duplicatesAreGroupedSeparatelyFromEquippedCopy() throws Exception {
        give("VERY_STICK", 2);
        give("SOGGY_RAINCOAT", 3);

        mvc.perform(get("/api/characters/{id}/inventory", id))
                .andExpect(jsonPath("$.items.length()").value(3))
                .andExpect(jsonPath("$.items[0].code").value("VERY_STICK"))
                .andExpect(jsonPath("$.items[0].equipped").value(true))
                .andExpect(jsonPath("$.items[0].quantity").value(1))
                .andExpect(jsonPath("$.items[1].code").value("VERY_STICK"))
                .andExpect(jsonPath("$.items[1].equipped").value(false))
                .andExpect(jsonPath("$.items[1].quantity").value(2))
                .andExpect(jsonPath("$.items[2].code").value("SOGGY_RAINCOAT"))
                .andExpect(jsonPath("$.items[2].quantity").value(3));
    }

    @Test
    void sellingPaysGoldAndShrinksTheStack() throws Exception {
        give("SOGGY_RAINCOAT", 3);

        sell("SOGGY_RAINCOAT", 2)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gold").value(10))
                .andExpect(jsonPath("$.items[1].quantity").value(1));

        sell("SOGGY_RAINCOAT", 1)
                .andExpect(jsonPath("$.gold").value(15))
                .andExpect(jsonPath("$.items.length()").value(1));

        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.gold").value(15));
    }

    @Test
    void materialsCanOnlyBeCraftedWithOrSold() throws Exception {
        give("DOGE_FUR", 1);
        String body = mvc.perform(get("/api/characters/{id}/inventory", id)).andReturn().getResponse().getContentAsString();
        String furId = JsonPath.read(body, "$.items[1].id");

        mvc.perform(post("/api/characters/{id}/inventory/{item}/equip", id, furId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Doge Fur is a crafting material. Take it to a workbench."));
        mvc.perform(post("/api/characters/{id}/inventory/{item}/use", id, furId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Doge Fur is a crafting material. Take it to a workbench."));
        sell("DOGE_FUR", 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gold").value(3));
    }

    private String itemId(String code) throws Exception {
        String body = mvc.perform(get("/api/characters/{id}/inventory", id)).andReturn().getResponse().getContentAsString();
        return JsonPath.<List<String>>read(body, "$.items[?(@.code == '" + code + "')].id").getFirst();
    }

    @Test
    void twoHandedWeaponAndOffHandShareThePaws() throws Exception {
        give("POT_LID", 1);
        give("LEGENDARY_BONK", 1);

        mvc.perform(post("/api/characters/{id}/inventory/{item}/equip", id, itemId("POT_LID")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[?(@.code == 'POT_LID')].slot").value("OFF_HAND"))
                .andExpect(jsonPath("$.items[?(@.code == 'POT_LID')].offHandKind").value("SHIELD"))
                .andExpect(jsonPath("$.items[?(@.code == 'POT_LID')].equipped").value(true))
                .andExpect(jsonPath("$.items[?(@.code == 'VERY_STICK')].equipped").value(true));

        mvc.perform(post("/api/characters/{id}/inventory/{item}/equip", id, itemId("LEGENDARY_BONK")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[?(@.code == 'LEGENDARY_BONK')].twoHanded").value(true))
                .andExpect(jsonPath("$.items[?(@.code == 'LEGENDARY_BONK')].equipped").value(true))
                .andExpect(jsonPath("$.items[?(@.code == 'POT_LID')].equipped").value(false))
                .andExpect(jsonPath("$.items[?(@.code == 'VERY_STICK')].equipped").value(false));
    }

    @Test
    void gearPassivesShowUpOnItemsAndStats() throws Exception {
        give("SOGGY_RAINCOAT", 1);

        mvc.perform(post("/api/characters/{id}/inventory/{item}/equip", id, itemId("SOGGY_RAINCOAT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[?(@.code == 'SOGGY_RAINCOAT')].passives[0].effect").value("WATER_RESIST"))
                .andExpect(jsonPath("$.items[?(@.code == 'SOGGY_RAINCOAT')].passives[0].amount").value(10))
                .andExpect(jsonPath("$.stats.resistances.water").value(10))
                .andExpect(jsonPath("$.stats.resistances.fire").value(0));
    }

    @Test
    void cannotSellEquippedItem() throws Exception {
        sell("VERY_STICK", 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cannot sell what you are wearing. Unequip it first."));
    }

    @Test
    void cannotSellMoreThanOwned() throws Exception {
        give("SOGGY_RAINCOAT", 2);

        sell("SOGGY_RAINCOAT", 3)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Only 2 to sell, not 3. Much math."));
    }

    @Test
    void cannotSellKeyItem() throws Exception {
        give("LIBRARY_CARD", 1);

        sell("LIBRARY_CARD", 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Library Card is a key item. Much important. Can't sell it."));

        mvc.perform(get("/api/characters/{id}/inventory", id))
                .andExpect(jsonPath("$.items[?(@.code == 'LIBRARY_CARD')].keyItem").value(true));
    }

    @Test
    void sellingUnknownItemIs404() throws Exception {
        sell("LEGENDARY_BONK", 1).andExpect(status().isNotFound());
    }

    @Test
    void sellingRequiresPositiveQuantity() throws Exception {
        give("SOGGY_RAINCOAT", 1);

        sell("SOGGY_RAINCOAT", 0).andExpect(status().isBadRequest());
    }

    @Test
    void cannotSellDuringAFight() throws Exception {
        give("SOGGY_RAINCOAT", 1);
        startFight();

        sell("SOGGY_RAINCOAT", 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No time for selling stuff mid-fight. Such danger!"));
    }
}
