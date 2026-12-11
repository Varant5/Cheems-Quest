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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class GymEnemyApiTest {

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
    void createSeasonedCheems() throws Exception {
        rng.reset();
        mvc = TestPlayers.newPlayer(context);
        id = TestPlayers.createCharacter(mvc);
        TestPlayers.gainExperience(context, id, 300);
    }

    private ResultActions move(String direction) throws Exception {
        return mvc.perform(post("/api/characters/{id}/move", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"direction\": \"" + direction + "\"}"));
    }

    private ResultActions bonk(int target) throws Exception {
        return mvc.perform(post("/api/characters/{id}/encounter/action", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"skill\": \"BONK\", \"target\": " + target + "}"));
    }

    @Test
    void fitnessDogeWarmsUpOnTheFitnessFloorAndThenRests() throws Exception {
        TestPlayers.teleport(context, id, "BUFF_DOGE_RECEPTION");
        TestPlayers.giveItem(context, id, "GYM_CARD");
        rng.set(0.5);
        move("UP").andExpect(jsonPath("$.encounter.enemies[0].code").value("FITNESS_DOGE"));

        rng.set(0.7);
        bonk(0)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log", hasItem("Fitness Doge uses Quick Steps!")))
                .andExpect(jsonPath("$.log", hasItem("Fitness Doge is warmed up and moves again!")))
                .andExpect(jsonPath("$.events[?(@.type == 'EXTRA_TURN')].actor").value(0));

        bonk(0)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.log", not(hasItem("Fitness Doge uses Quick Steps!"))));
    }

    @Test
    void influencerBlindsThenGoesLiveAndAFanJoins() throws Exception {
        TestPlayers.startFight(context, id, "INFLUENCER_DOGE");
        rng.set(0.9);

        bonk(0)
                .andExpect(jsonPath("$.log", hasItem("Cheems is blinded by the flash! The next attack will miss.")))
                .andExpect(jsonPath("$.encounter.playerStatuses[0].type").value("BLIND"));

        rng.set(0.5);
        bonk(0)
                .andExpect(jsonPath("$.log", hasItem("Cheems can't see a thing and misses Influencer Doge.")))
                .andExpect(jsonPath("$.log", hasItem("Influencer Doge uses Fame!")))
                .andExpect(jsonPath("$.log", hasItem("New Year New Me Doge spots the livestream and joins the fight!")))
                .andExpect(jsonPath("$.events[?(@.type == 'SUMMON')].target").value(1))
                .andExpect(jsonPath("$.encounter.enemies.length()").value(2))
                .andExpect(jsonPath("$.encounter.enemies[1].code").value("NEW_YEAR_NEW_ME_DOGE"))
                .andExpect(jsonPath("$.encounter.enemies[1].hp").value(40))
                .andExpect(jsonPath("$.encounter.enemies[1].statuses[0].type").value("STUN"));
        Boolean summonUsed = transaction.execute(status -> encounters
                .findByCharacterIdAndStatus(UUID.fromString(id), BattleStatus.PLAYER_TURN).orElseThrow()
                .isSummonUsed());
        assertThat(summonUsed).isTrue();

        bonk(0)
                .andExpect(jsonPath("$.log", hasItem("New Year New Me Doge is stunned and can't move.")))
                .andExpect(jsonPath("$.log", not(hasItem("Influencer Doge uses Fame!"))))
                .andExpect(jsonPath("$.encounter.enemies.length()").value(2));
    }
}
