package com.cheemsquest.api;

import com.cheemsquest.persistence.Encounter;
import com.cheemsquest.persistence.EncounterRepository;
import com.cheemsquest.persistence.EnemyRepository;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.ItemRepository;
import com.cheemsquest.persistence.LocationRepository;
import com.cheemsquest.persistence.Quest;
import com.cheemsquest.persistence.QuestProgress;
import com.cheemsquest.persistence.QuestProgressRepository;
import com.cheemsquest.persistence.QuestRepository;
import com.cheemsquest.engine.quest.QuestStatus;
import com.cheemsquest.engine.skilltree.Talent;
import com.jayway.jsonpath.JsonPath;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.WebApplicationContext;

import java.util.Arrays;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.IntStream;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

final class TestPlayers {

    static final String PASSWORD = "much-secret-very-safe";

    private TestPlayers() {
    }

    static String uniqueUsername() {
        return "doge_" + UUID.randomUUID().toString().substring(0, 8);
    }

    static MockMvc anonymous(WebApplicationContext context) {
        return webAppContextSetup(context).apply(springSecurity()).build();
    }

    static MockMvc newPlayer(WebApplicationContext context) throws Exception {
        return as(context, register(anonymous(context), uniqueUsername()));
    }

    static MockMvc as(WebApplicationContext context, String token) {
        return webAppContextSetup(context)
                .apply(springSecurity())
                .defaultRequest(get("/").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .build();
    }

    static String register(MockMvc mvc, String username) throws Exception {
        String body = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"" + username + "\", \"password\": \"" + PASSWORD + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    static String createCharacter(MockMvc mvc) throws Exception {
        return createCharacter(mvc, "Cheems", "WARRIOR");
    }

    static String createCharacter(MockMvc mvc, String name, String characterClass) throws Exception {
        String body = mvc.perform(post("/api/characters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"" + name + "\", \"characterClass\": \"" + characterClass + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    static void gainExperience(WebApplicationContext context, String characterId, int amount) {
        update(context, characterId, character -> character.gainExperience(amount));
    }

    static void giveItem(WebApplicationContext context, String characterId, String itemCode) {
        ItemRepository items = context.getBean(ItemRepository.class);
        update(context, characterId, character -> character.addItem(items.findById(itemCode).orElseThrow()));
    }

    static void equipItem(WebApplicationContext context, String characterId, String itemCode) {
        ItemRepository items = context.getBean(ItemRepository.class);
        update(context, characterId, character ->
                character.equip(character.addItem(items.findById(itemCode).orElseThrow())));
    }

    static void completeQuest(WebApplicationContext context, String characterId, String questCode) {
        QuestRepository quests = context.getBean(QuestRepository.class);
        QuestProgressRepository progresses = context.getBean(QuestProgressRepository.class);
        update(context, characterId, character -> {
            Quest quest = quests.findById(questCode).orElseThrow();
            QuestProgress progress = new QuestProgress(character, quest);
            IntStream.range(0, quest.getRequiredAmount()).forEach(i -> progress.advance());
            if (progress.getStatus() == QuestStatus.READY) {
                progress.turnIn();
            }
            progresses.save(progress);
        });
    }

    static void startQuest(WebApplicationContext context, String characterId, String questCode) {
        QuestRepository quests = context.getBean(QuestRepository.class);
        QuestProgressRepository progresses = context.getBean(QuestProgressRepository.class);
        update(context, characterId, character ->
                progresses.save(new QuestProgress(character, quests.findById(questCode).orElseThrow())));
    }

    static void grantTalents(WebApplicationContext context, String characterId, Talent... talents) {
        JdbcTemplate jdbc = context.getBean(JdbcTemplate.class);
        for (Talent talent : talents) {
            jdbc.update("insert into learned_talent (character_id, talent_code) values (?, ?)",
                    UUID.fromString(characterId), talent.name());
        }
    }

    static void startFight(WebApplicationContext context, String characterId, String... enemyCodes) {
        EnemyRepository enemies = context.getBean(EnemyRepository.class);
        EncounterRepository encounters = context.getBean(EncounterRepository.class);
        update(context, characterId, character -> encounters.save(new Encounter(character,
                Arrays.stream(enemyCodes).map(code -> enemies.findById(code).orElseThrow()).toList())));
    }

    static void teleport(WebApplicationContext context, String characterId, String locationCode) {
        LocationRepository locations = context.getBean(LocationRepository.class);
        update(context, characterId, character -> character.moveTo(locations.findById(locationCode).orElseThrow()));
    }

    static void visit(WebApplicationContext context, String characterId, String... locationCodes) {
        LocationRepository locations = context.getBean(LocationRepository.class);
        update(context, characterId, character -> {
            var here = character.getLocation();
            for (String code : locationCodes) {
                character.moveTo(locations.findById(code).orElseThrow());
            }
            character.moveTo(here);
        });
    }

    static void update(WebApplicationContext context, String characterId, Consumer<GameCharacter> change) {
        GameCharacterRepository characters = context.getBean(GameCharacterRepository.class);
        context.getBean(TransactionTemplate.class).executeWithoutResult(status ->
                change.accept(characters.findById(UUID.fromString(characterId)).orElseThrow()));
    }
}
