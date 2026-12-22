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

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class SkillTreeApiTest {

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

    private ResultActions learn(String talent) throws Exception {
        return mvc.perform(post("/api/characters/{id}/skill-tree/learn", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"talent\": \"" + talent + "\"}"));
    }

    private ResultActions act(String skill) throws Exception {
        return mvc.perform(post("/api/characters/{id}/encounter/action", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"skill\": \"" + skill + "\"}"));
    }

    private void enterBasement() throws Exception {
        rng.set(0.5);
        mvc.perform(post("/api/characters/{id}/move", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\": \"EAST\"}"))
                .andExpect(jsonPath("$.encounter.status").value("PLAYER_TURN"));
    }

    @Test
    void freshCharacterKnowsOnlyBonk() throws Exception {
        mvc.perform(get("/api/characters/{id}/skill-tree", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").value(1))
                .andExpect(jsonPath("$.skillPoints").value(0))
                .andExpect(jsonPath("$.talents", hasSize(17)))
                .andExpect(jsonPath("$.talents[?(@.state == 'LEARNED')].code", containsInAnyOrder("BONK")))
                .andExpect(jsonPath("$.talents[?(@.state == 'AVAILABLE')].code",
                        containsInAnyOrder("BUFF_PAWS", "EXTRA_CHONK", "SUCH_WEALTH")))
                .andExpect(jsonPath("$.talents[?(@.code == 'BONK')].links[*]",
                        containsInAnyOrder("BUFF_PAWS", "EXTRA_CHONK", "SUCH_WEALTH")))
                .andExpect(jsonPath("$.talents[?(@.code == 'BUFF_PAWS')].effect", containsInAnyOrder("STRENGTH")))
                .andExpect(jsonPath("$.talents[?(@.code == 'BUFF_PAWS')].amount", containsInAnyOrder(1)))
                .andExpect(jsonPath("$.talents[?(@.code == 'BONK')].active", containsInAnyOrder(true)));
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.skillPoints").value(0));
    }

    @Test
    void levelUpGivesAPointThatBuysAPassive() throws Exception {
        TestPlayers.gainExperience(context, id, 50);
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.skillPoints").value(1))
                .andExpect(jsonPath("$.stats.attributePoints").value(2))
                .andExpect(jsonPath("$.stats.physicalAttack").value(12));

        learn("BUFF_PAWS")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skillPoints").value(0))
                .andExpect(jsonPath("$.talents[?(@.code == 'BUFF_PAWS')].state", containsInAnyOrder("LEARNED")))
                .andExpect(jsonPath("$.talents[?(@.code == 'BITE')].state", containsInAnyOrder("AVAILABLE")));
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.skillPoints").value(0))
                .andExpect(jsonPath("$.stats.physicalAttack").value(14));
    }

    @Test
    void extraChonkRaisesMaxHp() throws Exception {
        TestPlayers.gainExperience(context, id, 50);

        learn("EXTRA_CHONK").andExpect(status().isOk());

        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.maxHp").value(72))
                .andExpect(jsonPath("$.hp").value(60));
    }

    @Test
    void cannotLearnWithoutPoints() throws Exception {
        learn("BUFF_PAWS")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No skill points left. Bonk more, level up."));
    }

    @Test
    void cannotLearnTwice() throws Exception {
        TestPlayers.gainExperience(context, id, 150);
        learn("BUFF_PAWS");

        learn("BUFF_PAWS")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cheems already knows Buff Paws. Much smart."));
        learn("BONK")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cheems already knows Bonk. Much smart."));
    }

    @Test
    void cannotSkipAheadInTheTree() throws Exception {
        TestPlayers.gainExperience(context, id, 500);

        learn("BONKING_SPIN")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Bonking Spin is too far away. Learn a talent next to it first."));
    }

    @Test
    void cannotStudyMidFight() throws Exception {
        TestPlayers.gainExperience(context, id, 50);
        enterBasement();

        learn("BUFF_PAWS")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No time to study mid-fight. Such danger!"));
    }

    @Test
    void unknownTalentIs400() throws Exception {
        learn("MUCH_WOW").andExpect(status().isBadRequest());
        mvc.perform(post("/api/characters/{id}/skill-tree/learn", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cannotPeekAtSomeoneElsesTree() throws Exception {
        MockMvc stranger = TestPlayers.newPlayer(context);

        stranger.perform(get("/api/characters/{id}/skill-tree", id)).andExpect(status().isForbidden());
    }

    private ResultActions reset() throws Exception {
        return mvc.perform(post("/api/characters/{id}/skill-tree/reset", id));
    }

    private ResultActions upgrade(String talent) throws Exception {
        return mvc.perform(post("/api/characters/{id}/skill-tree/upgrade", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"talent\": \"" + talent + "\"}"));
    }

    @Test
    void upgradingASkillSpendsAPointPerRank() throws Exception {
        TestPlayers.gainExperience(context, id, 300);

        upgrade("BONK")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skillPoints").value(2))
                .andExpect(jsonPath("$.talents[?(@.code == 'BONK')].rank", containsInAnyOrder(2)))
                .andExpect(jsonPath("$.talents[?(@.code == 'BONK')].maxRank", containsInAnyOrder(3)));
        upgrade("BONK")
                .andExpect(jsonPath("$.skillPoints").value(1))
                .andExpect(jsonPath("$.talents[?(@.code == 'BONK')].rank", containsInAnyOrder(3)));

        upgrade("BONK")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Bonk is already at rank 3. Much mastery."));
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.skillPoints").value(1));
    }

    @Test
    void onlyLearnedSkillsCanBeUpgraded() throws Exception {
        TestPlayers.gainExperience(context, id, 150);

        upgrade("BITE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cheems has to learn Bite before upgrading it."));
        learn("BUFF_PAWS");
        upgrade("BUFF_PAWS")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Buff Paws is already at rank 1. Much mastery."));
    }

    @Test
    void upgradeNeedsAPoint() throws Exception {
        upgrade("BONK")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No skill points left. Bonk more, level up."));
    }

    @Test
    void resetRefundsUpgradesToo() throws Exception {
        TestPlayers.gainExperience(context, id, 150);
        upgrade("BONK");
        learn("BUFF_PAWS");
        TestPlayers.update(context, id, cheems -> cheems.addGold(50));

        mvc.perform(get("/api/characters/{id}/skill-tree", id))
                .andExpect(jsonPath("$.resetCost").value(50));
        reset()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skillPoints").value(2))
                .andExpect(jsonPath("$.talents[?(@.code == 'BONK')].rank", containsInAnyOrder(1)));
    }

    @Test
    void upgradedBonkHitsHarder() throws Exception {
        TestPlayers.gainExperience(context, id, 150);
        upgrade("BONK");
        upgrade("BONK");
        TestPlayers.startFight(context, id, "KAREN_DOGE");
        rng.set(0.5);

        act("BONK")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.events[?(@.type == 'HIT' && @.actor == -1)].amount", containsInAnyOrder(11)));
    }

    private void learnChonkAndPaws(int gold) throws Exception {
        TestPlayers.gainExperience(context, id, 150);
        learn("BUFF_PAWS");
        learn("EXTRA_CHONK");
        TestPlayers.update(context, id, cheems -> {
            cheems.addGold(gold);
            cheems.updateHp(70);
        });
    }

    @Test
    void resetInTheDoghouseRefundsPointsForGold() throws Exception {
        learnChonkAndPaws(60);
        mvc.perform(get("/api/characters/{id}/skill-tree", id))
                .andExpect(jsonPath("$.resetCost").value(50))
                .andExpect(jsonPath("$.resetHere").value(true));

        reset()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skillPoints").value(2))
                .andExpect(jsonPath("$.resetCost").value(0))
                .andExpect(jsonPath("$.talents[?(@.state == 'LEARNED')].code", containsInAnyOrder("BONK")));
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.gold").value(10))
                .andExpect(jsonPath("$.stats.physicalAttack").value(12))
                .andExpect(jsonPath("$.maxHp").value(60))
                .andExpect(jsonPath("$.hp").value(60));
    }

    @Test
    void resetOnlyWorksInASafehouse() throws Exception {
        learnChonkAndPaws(60);
        rng.set(0.99);
        mvc.perform(post("/api/characters/{id}/move", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\": \"NORTH\"}"))
                .andExpect(jsonPath("$.encounter").doesNotExist());
        mvc.perform(get("/api/characters/{id}/skill-tree", id))
                .andExpect(jsonPath("$.resetHere").value(false));

        reset()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Only a safehouse is cozy enough to forget things. Find one first."));
    }

    @Test
    void resetNeedsSomethingToForgetAndEnoughGold() throws Exception {
        reset()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Nothing to forget. Such empty head."));

        learnChonkAndPaws(49);

        reset()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Forgetting costs 50 gold. Much poor."));
    }

    @Test
    void cannotResetMidFight() throws Exception {
        learnChonkAndPaws(60);
        enterBasement();

        reset()
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No time to forget things mid-fight. Such danger!"));
    }

    @Test
    void unlearnedSkillCannotBeUsedInAFight() throws Exception {
        enterBasement();

        act("BITE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cheems hasn't learned Bite yet. Check the skill tree."));
        act("BONKING_SPIN").andExpect(status().isConflict());
        act("BONK").andExpect(status().isOk());
    }

    @Test
    void learnedSkillWorksInAFight() throws Exception {
        TestPlayers.gainExperience(context, id, 150);
        learn("BUFF_PAWS");
        learn("BITE").andExpect(status().isOk());
        enterBasement();

        act("BITE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log[0]").value("Cheems uses Bite!"));
    }
}
