package com.cheemsquest.api;

import com.cheemsquest.TestRandomConfiguration;
import com.cheemsquest.TestRandomConfiguration.SettableRandom;
import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.engine.skilltree.Talent;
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
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class ClassSkillApiTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SettableRandom rng;

    private MockMvc mvc;

    @BeforeEach
    void newPlayer() throws Exception {
        rng.reset();
        mvc = TestPlayers.newPlayer(context);
    }

    private ResultActions learn(String id, String talent) throws Exception {
        return mvc.perform(post("/api/characters/{id}/skill-tree/learn", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"talent\": \"" + talent + "\"}"));
    }

    private ResultActions act(String id, String skill) throws Exception {
        return mvc.perform(post("/api/characters/{id}/encounter/action", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"skill\": \"" + skill + "\"}"));
    }

    private void enterBasement(String id) throws Exception {
        rng.set(0.5);
        mvc.perform(post("/api/characters/{id}/move", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\": \"EAST\"}"))
                .andExpect(jsonPath("$.encounter.status").value("PLAYER_TURN"));
    }

    @Test
    void mageGetsTheWizardTreeWithItsLayout() throws Exception {
        String id = TestPlayers.createCharacter(mvc, "Wizard", "MAGE");

        mvc.perform(get("/api/characters/{id}/skill-tree", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.characterClass").value("MAGE"))
                .andExpect(jsonPath("$.talents", hasSize(18)))
                .andExpect(jsonPath("$.talents[?(@.state == 'LEARNED')].code", contains("STAFF_HIT")))
                .andExpect(jsonPath("$.talents[?(@.state == 'AVAILABLE')].code",
                        containsInAnyOrder("GALAXY_BRAIN", "EXTRA_CHONK", "SUCH_WEALTH")))
                .andExpect(jsonPath("$.talents[?(@.code == 'STAFF_HIT')].column", contains(2)))
                .andExpect(jsonPath("$.talents[?(@.code == 'STAFF_HIT')].row", contains(0)))
                .andExpect(jsonPath("$.talents[?(@.code == 'STAFF_HIT')].hint", contains("bonk, +3 mana")))
                .andExpect(jsonPath("$.talents[?(@.code == 'EARTHQUAKE')].column", contains(3)))
                .andExpect(jsonPath("$.talents[?(@.code == 'GALAXY_BRAIN')].effect", contains("INTELLIGENCE")));
    }

    @Test
    void mageStartsWithAStaffHitThatGivesManaBack() throws Exception {
        String id = TestPlayers.createCharacter(mvc, "Wizard", "MAGE");
        enterBasement(id);

        act(id, "STAFF_HIT")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log[0]").value("Wizard uses Staff Hit!"))
                .andExpect(jsonPath("$.log[1]").value("Wild Karen Doge loses 11 HP."));
    }

    @Test
    void spellsNeedTheirElementOnTheWeaponOrOffHand() throws Exception {
        String id = TestPlayers.createCharacter(mvc, "Wizard", "MAGE");
        TestPlayers.grantTalents(context, id, Talent.FIRE_BREATH, Talent.WATER_SPLASH, Talent.EARTH_SPIKE);
        enterBasement(id);

        act(id, "WATER_SPLASH")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Water Splash needs a water weapon or off-hand. Check your gear."));
        act(id, "EARTH_SPIKE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Earth Spike needs an earth weapon or off-hand. Check your gear."));
        act(id, "FIRE_BREATH").andExpect(status().isOk());

        TestPlayers.equipItem(context, id, "WATER_BALLOON_ORB");
        act(id, "WATER_SPLASH").andExpect(status().isOk());
        mvc.perform(get("/api/characters/{id}/skill-tree", id))
                .andExpect(jsonPath("$.talents[?(@.code == 'WATER_SPLASH')].element", contains("WATER")))
                .andExpect(jsonPath("$.talents[?(@.code == 'STAFF_HIT')].element", contains(nullValue())));
    }

    @Test
    void manaNapLeavesTheWizardTooDrowsyForAnother() throws Exception {
        String id = TestPlayers.createCharacter(mvc, "Wizard", "MAGE");
        TestPlayers.grantTalents(context, id, Talent.MANA_NAP);
        TestPlayers.update(context, id, character -> character.updateHp(20));
        enterBasement(id);

        act(id, "MANA_NAP")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log", hasItem("Wizard gets drowsy. No more naps next turn.")))
                .andExpect(jsonPath("$.encounter.playerStatuses[0].type").value("DROWSY"))
                .andExpect(jsonPath("$.encounter.playerStatuses[0].turns").value(1));

        act(id, "MANA_NAP")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Wizard is too drowsy for another Mana Nap. 1 more turn. Much yawn."));
    }

    @Test
    void classesCannotBorrowEachOthersTalents() throws Exception {
        String wizard = TestPlayers.createCharacter(mvc, "Wizard", "MAGE");
        TestPlayers.gainExperience(context, wizard, 50);

        learn(wizard, "BUFF_PAWS")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Buff Paws is not in the Such Wizard skill tree. Such confuse."));
        learn(wizard, "GALAXY_BRAIN").andExpect(status().isOk());
        mvc.perform(get("/api/characters/{id}", wizard))
                .andExpect(jsonPath("$.stats.attributes.intelligence").value(6))
                .andExpect(jsonPath("$.stats.magicAttack").value(14));
    }

    @Test
    void warriorsCannotCastSpells() throws Exception {
        String id = TestPlayers.createCharacter(mvc);
        enterBasement(id);

        act(id, "STAFF_HIT")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cheems hasn't learned Staff Hit yet. Check the skill tree."));
    }

    @Test
    void stilettoStartsEveryFightInTheShadows() throws Exception {
        String id = TestPlayers.createCharacter(mvc, "Sneaky", "ROGUE");
        TestPlayers.equipItem(context, id, "MUCH_SNEAK_STILETTO");
        rng.set(0.5);

        mvc.perform(post("/api/characters/{id}/move", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\": \"EAST\"}"))
                .andExpect(jsonPath("$.encounter.status").value("PLAYER_TURN"))
                .andExpect(jsonPath("$.encounter.playerStatuses[0].type").value("HIDDEN"))
                .andExpect(jsonPath("$.encounter.playerStatuses[0].turns").value(1));
    }

    @Test
    void rogueStartsWithClawSwipe() throws Exception {
        String id = TestPlayers.createCharacter(mvc, "Sneaky", "ROGUE");
        enterBasement(id);

        act(id, "CLAW_SWIPE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log[0]").value("Sneaky uses Claw Swipe!"));
        act(id, "BONK")
                .andExpect(status().isConflict());
    }

    @Test
    void stealEmptiesAnEnemysPocketsOnlyOnce() throws Exception {
        String id = TestPlayers.createCharacter(mvc, "Sneaky", "ROGUE");
        TestPlayers.grantTalents(context, id, Talent.STEAL);
        enterBasement(id);

        act(id, "STEAL")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log", hasItem("Yoink! Sneaky goes through Wild Karen Doge's pockets.")))
                .andExpect(jsonPath("$.log", hasItem(
                        "Wild Karen Doge suddenly feels much lighter. Such empty pockets.")))
                .andExpect(jsonPath("$.encounter.enemies[0].statuses[0].type").value("ROBBED"));
        mvc.perform(get("/api/characters/{id}", id)).andExpect(jsonPath("$.gold").value(greaterThan(0)));

        act(id, "STEAL")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log", not(hasItem("Yoink! Sneaky goes through Wild Karen Doge's pockets."))));
    }

    @Test
    void eachClassStartsWithItsOwnWeaponAndCannotWearOthers() throws Exception {
        String wizard = TestPlayers.createCharacter(mvc, "Wizard", "MAGE");
        String sneaky = TestPlayers.createCharacter(mvc, "Sneaky", "ROGUE");
        TestPlayers.giveItem(context, wizard, "VERY_STICK");

        String inventory = mvc.perform(get("/api/characters/{id}/inventory", wizard))
                .andExpect(jsonPath("$.items[0].code").value("APPRENTICE_WAND"))
                .andExpect(jsonPath("$.items[0].equipped").value(true))
                .andExpect(jsonPath("$.items[0].requiredClass").value("MAGE"))
                .andExpect(jsonPath("$.stats.magicAttack").value(12))
                .andReturn().getResponse().getContentAsString();
        String stick = JsonPath.<List<String>>read(inventory, "$.items[?(@.code == 'VERY_STICK')].id").getFirst();

        mvc.perform(post("/api/characters/{id}/inventory/{item}/equip", wizard, stick))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Such Wizard can't use Very Stick. Much confuse."));
        mvc.perform(get("/api/characters/{id}/inventory", sneaky))
                .andExpect(jsonPath("$.items[0].code").value("RUSTY_DAGGER"))
                .andExpect(jsonPath("$.stats.physicalAttack").value(13))
                .andExpect(jsonPath("$.stats.attributes.agility").value(5));
    }
}
