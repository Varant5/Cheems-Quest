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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Damage numbers assume a constant roll of 0.5 (neutral damage) unless stated otherwise.
@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class EncounterApiTest {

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

    private ResultActions postJson(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions move(String direction) throws Exception {
        return postJson("/api/characters/" + id + "/move", "{\"direction\": \"" + direction + "\"}");
    }

    private ResultActions act(String skill) throws Exception {
        return postJson("/api/characters/" + id + "/encounter/action", "{\"skill\": \"" + skill + "\"}");
    }

    @Test
    void enemiesShowTheirElementalResistances() throws Exception {
        TestPlayers.startFight(context, id, "SOGGY_SHIBE", "KAREN_DOGE");

        mvc.perform(get("/api/characters/{id}/encounter", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enemies[0].resistances.water").value(50))
                .andExpect(jsonPath("$.enemies[0].resistances.lightning").value(-25))
                .andExpect(jsonPath("$.enemies[0].resistances.fire").value(0))
                .andExpect(jsonPath("$.enemies[1].resistances.water").value(0));
    }

    @Test
    void enemiesAnnounceTheirNextMoveAndKeepTheirWord() throws Exception {
        rng.set(0.5);
        String started = move("EAST")
                .andExpect(jsonPath("$.encounter.enemies[0].intent.kind").value("ATTACK"))
                .andReturn().getResponse().getContentAsString();
        String announced = JsonPath.read(started, "$.encounter.enemies[0].intent.skill");

        act("BONK")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.events[?(@.type == 'SKILL' && @.actor == 0)].skill", hasItem(announced)))
                .andExpect(jsonPath("$.encounter.enemies[0].intent.name").isString());
    }

    @Test
    void enteringDangerousLocationCanStartAFight() throws Exception {
        rng.set(0.5);

        move("EAST")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("You enter Karen's Basement. Wild Karen Doge blocks the path!"))
                .andExpect(jsonPath("$.encounter.status").value("PLAYER_TURN"))
                .andExpect(jsonPath("$.encounter.enemies[0].code").value("KAREN_DOGE"))
                .andExpect(jsonPath("$.encounter.enemies[0].hp").value(35));

        mvc.perform(get("/api/characters/{id}/encounter", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enemies[0].name").value("Wild Karen Doge"));
    }

    @Test
    void peacefulWalkHasNoEncounter() throws Exception {
        move("EAST")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("You enter Karen's Basement."))
                .andExpect(jsonPath("$.encounter").doesNotExist());

        mvc.perform(get("/api/characters/{id}/encounter", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void cannotRunFromAFight() throws Exception {
        rng.set(0.5);
        move("EAST");

        move("WEST")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("You can't run from Wild Karen Doge. Fight!"));
    }

    @Test
    void fightAgainstKarenEndsInVictoryAndStateIsPersistedBetweenRequests() throws Exception {
        TestPlayers.grantTalents(context, id, Talent.BITE);
        rng.set(0.5);
        move("EAST");

        act("BONK")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLAYER_TURN"))
                .andExpect(jsonPath("$.log", contains(
                        "Cheems uses Bonk!",
                        "Wild Karen Doge loses 10 HP.",
                        "Wild Karen Doge uses Bonk!",
                        "Cheems loses 8 HP.")))
                .andExpect(jsonPath("$.hp").value(52))
                .andExpect(jsonPath("$.encounter.enemies[0].hp").value(25))
                .andExpect(jsonPath("$.events[*].type", contains("SKILL", "HIT", "SKILL", "HIT")))
                .andExpect(jsonPath("$.events[*].actor", contains(-1, -1, 0, 0)))
                .andExpect(jsonPath("$.events[*].skill", contains("BONK", "BONK", "BONK", "BONK")))
                .andExpect(jsonPath("$.events[1].target").value(0))
                .andExpect(jsonPath("$.events[1].amount").value(10))
                .andExpect(jsonPath("$.events[3].target").value(-1))
                .andExpect(jsonPath("$.events[3].text").value("Cheems loses 8 HP."));

        act("BONK")
                .andExpect(jsonPath("$.hp").value(44))
                .andExpect(jsonPath("$.encounter.enemies[0].hp").value(15));

        act("BITE")
                .andExpect(jsonPath("$.status").value("VICTORY"))
                .andExpect(jsonPath("$.log", hasItem("Wild Karen Doge is down!")))
                .andExpect(jsonPath("$.events[*].type", contains("SKILL", "HIT", "DOWN")))
                .andExpect(jsonPath("$.log", hasItem(containsString("VICTORY!"))))
                .andExpect(jsonPath("$.log[-3]").value("Cheems gains 20 EXP."))
                .andExpect(jsonPath("$.log[-2]").value("Cheems finds 8 gold."))
                .andExpect(jsonPath("$.log[-1]").value("Loot! Wild Karen Doge drops Sneaky Dagger (RARE)."))
                .andExpect(jsonPath("$.hp").value(44));

        mvc.perform(get("/api/characters/{id}/encounter", id))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.level").value(1))
                .andExpect(jsonPath("$.experience").value(20))
                .andExpect(jsonPath("$.experienceForNextLevel").value(50));
    }

    @Test
    void bigBrainAndSuchWealthBoostFightRewards() throws Exception {
        TestPlayers.grantTalents(context, id, Talent.BITE, Talent.SUCH_WEALTH, Talent.BIG_BRAIN);
        rng.set(0.5);
        move("EAST");
        act("BONK");
        act("BONK");

        act("BITE")
                .andExpect(jsonPath("$.status").value("VICTORY"))
                .andExpect(jsonPath("$.log[-3]").value("Cheems gains 21 EXP (+1 talent bonus)."))
                .andExpect(jsonPath("$.log[-2]").value("Cheems finds 9 gold (+1 talent bonus)."));
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.experience").value(21))
                .andExpect(jsonPath("$.gold").value(9));
    }

    @Test
    void criticalBorkMakesBonkCritMoreOften() throws Exception {
        rng.set(0.12);
        move("EAST");
        act("BONK").andExpect(jsonPath("$.events[1].type").value("HIT"));

        TestPlayers.grantTalents(context, id, Talent.CRITICAL_BORK);

        act("BONK").andExpect(jsonPath("$.events[1].type").value("CRITICAL"));
    }

    @Test
    void stonksPaysGoldForTheFinishingBlow() throws Exception {
        TestPlayers.grantTalents(context, id, Talent.STONKS);
        rng.set(0.5);
        move("EAST");
        act("BONK");
        act("BONK");

        act("STONKS")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLAYER_TURN"))
                .andExpect(jsonPath("$.log", hasItem("Wild Karen Doge loses 8 HP.")))
                .andExpect(jsonPath("$.log", not(hasItem(containsString("Much profit")))));

        act("STONKS")
                .andExpect(jsonPath("$.status").value("VICTORY"))
                .andExpect(jsonPath("$.log", hasItem("Much profit! Cheems cashes in 10 gold.")))
                .andExpect(jsonPath("$.log[-2]").value("Cheems finds 8 gold."));
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.gold").value(18));
    }

    @Test
    void stunningRespectNeedsAShield() throws Exception {
        TestPlayers.grantTalents(context, id, Talent.STUNNING_RESPECT);
        rng.set(0.5);
        move("EAST");

        act("STUNNING_RESPECT")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Stunning Respect needs a shield. Check your gear."));
        mvc.perform(get("/api/characters/{id}/skill-tree", id))
                .andExpect(jsonPath("$.talents[?(@.code == 'STUNNING_RESPECT')].requires").value("SHIELD"))
                .andExpect(jsonPath("$.talents[?(@.code == 'BONK')].requires", contains(nullValue())));
    }

    @Test
    void stunningRespectHitsSoftlyAndStuns() throws Exception {
        TestPlayers.grantTalents(context, id, Talent.STUNNING_RESPECT);
        TestPlayers.equipItem(context, id, "POT_LID");
        rng.set(0.5);
        move("EAST");

        act("STUNNING_RESPECT")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log", contains(
                        "Cheems uses Stunning Respect!",
                        "Wild Karen Doge loses 4 HP.",
                        "Wild Karen Doge is stunned! Such dizzy.",
                        "Wild Karen Doge is stunned and can't move.")))
                .andExpect(jsonPath("$.hp").value(60))
                .andExpect(jsonPath("$.encounter.enemies[0].hp").value(31));
    }

    @Test
    void cheemsCannotUseEnemySkills() throws Exception {
        rng.set(0.5);
        move("EAST");

        act("TOXIC_DROOL")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Cheems doesn't know Toxic Drool. Much confuse."));
        mvc.perform(get("/api/characters/{id}/encounter", id))
                .andExpect(jsonPath("$.enemies[0].hp").value(35));
    }

    @Test
    void napInTheDoghouseRestoresHp() throws Exception {
        TestPlayers.grantTalents(context, id, Talent.BITE);
        rng.set(0.5);
        move("EAST");
        act("BONK");
        act("BONK");
        act("BITE");

        move("WEST")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("You enter Cheems' Doghouse. Much nap. HP fully restored."))
                .andExpect(jsonPath("$.hp").value(60));
    }

    @Test
    void defeatRespawnsCharacterInTheLastSafehouseWithFullHp() throws Exception {
        TestPlayers.teleport(context, id, "BUFF_DOGE_RECEPTION");
        TestPlayers.startQuest(context, id, "LEG_DAY");
        TestPlayers.update(context, id, cheems -> {
            cheems.gainExperience(150);
            cheems.updateHp(1);
        });
        rng.set(0.2);
        move("DOWN")
                .andExpect(jsonPath("$.encounter.enemies[0].code").value("BUFF_DOGE"));

        String status = "PLAYER_TURN";
        String lastBody = "";
        for (int round = 0; round < 10 && status.equals("PLAYER_TURN"); round++) {
            lastBody = act("BONK").andReturn().getResponse().getContentAsString();
            status = JsonPath.read(lastBody, "$.status");
        }

        assertThat(status).isEqualTo("DEFEAT");
        assertThat(JsonPath.<String>read(lastBody, "$.log[-1]")).contains("faints and wakes up in Buff Doge Tower");
        mvc.perform(get("/api/characters/{id}", id))
                .andExpect(jsonPath("$.hp").value(60))
                .andExpect(jsonPath("$.location.code").value("BUFF_DOGE_RECEPTION"));
    }

    @Test
    void actingOutsideOfAFightIsNotAllowed() throws Exception {
        act("BONK")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Nothing to bonk here. Such peace."));
    }

    @Test
    void unknownSkillIs400() throws Exception {
        act("MUCH_LASER")
                .andExpect(status().isBadRequest());
    }

    @Test
    void targetOutOfRangeIsRejected() throws Exception {
        rng.set(0.5);
        move("EAST");

        postJson("/api/characters/" + id + "/encounter/action", """
                {"skill": "BONK", "target": 3}
                """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("There is no enemy at position 3."));
    }
}
