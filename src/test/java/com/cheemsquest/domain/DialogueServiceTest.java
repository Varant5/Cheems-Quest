package com.cheemsquest.domain;

import com.cheemsquest.TestRandomConfiguration;
import com.cheemsquest.TestRandomConfiguration.SettableRandom;
import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.domain.DialogueView.ChoiceView;
import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.quest.QuestStatus;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.LocationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

@SpringBootTest
@Transactional
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class DialogueServiceTest {

    @Autowired
    private DialogueService dialogueService;

    @Autowired
    private QuestService questService;

    @Autowired
    private CharacterService characterService;

    @Autowired
    private AuthService authService;

    @Autowired
    private GameCharacterRepository characters;

    @Autowired
    private LocationRepository locations;

    @Autowired
    private ApplicationEventPublisher events;

    @Autowired
    private SettableRandom rng;

    private UUID characterId;

    @BeforeEach
    void createCharacterInTheOffice() {
        rng.reset();
        PlayerView player = authService.register("owner_fan", "much-secret-very-safe");
        characterId = characterService.create(player.id(), "Cheems", CharacterClass.WARRIOR).id();
        cheems().moveTo(locations.findById("BUFF_DOGE_OFFICE").orElseThrow());
    }

    private GameCharacter cheems() {
        return characters.findById(characterId).orElseThrow();
    }

    private QuestStatus legDay() {
        return questService.statuses(cheems()).get("LEG_DAY");
    }

    private void readyForLegDay() {
        questService.startFor(cheems(), "KAREN_PROBLEMS", new GameLog());
        for (int i = 0; i < 3; i++) {
            events.publishEvent(new EnemyDefeatedEvent(characterId, "KAREN_DOGE", "Wild Karen Doge", 20, new GameLog()));
        }
        questService.turnIn(cheems(), "KAREN_PROBLEMS", new GameLog());
        cheems().gainExperience(300);
    }

    @Test
    void weakCheemsHearsNothingAboutTheBasement() {
        DialogueView greeting = dialogueService.talk(characterId, "OWNER");

        assertThat(greeting.node()).isEqualTo("OWNER_GREETING");
        assertThat(greeting.line()).startsWith("*mumbles*");
        assertThat(greeting.choices()).extracting(ChoiceView::index, ChoiceView::text).containsExactly(
                tuple(0, "Some problem in the basement?"),
                tuple(2, "Okay, goodbye."));

        DialogueView reply = dialogueService.answer(characterId, "OWNER", "OWNER_GREETING", 0);
        assertThat(reply.node()).isEqualTo("OWNER_TOO_WEAK");
        assertThat(reply.ended()).isTrue();
        assertThat(reply.choices()).isEmpty();
        assertThat(legDay()).isEqualTo(QuestStatus.LOCKED);
    }

    @Test
    void hiddenAnswersCannotBePicked() {
        assertThatThrownBy(() -> dialogueService.answer(characterId, "OWNER", "OWNER_GREETING", 1))
                .isInstanceOf(GameRuleException.class)
                .hasMessage("Owner Doge looks confused. That answer makes no sense right now.");
        assertThatThrownBy(() -> dialogueService.answer(characterId, "OWNER", "OWNER_GREETING", 7))
                .isInstanceOf(GameRuleException.class);
    }

    @Test
    void ownerGivesAndTakesBackLegDay() {
        readyForLegDay();

        DialogueView offer = dialogueService.answer(characterId, "OWNER", "OWNER_GREETING", 1);
        assertThat(offer.node()).isEqualTo("OWNER_OFFER");
        assertThat(offer.log()).containsExactly("Quest accepted: Never Skip Leg Day. Much determination.");
        assertThat(legDay()).isEqualTo(QuestStatus.ACTIVE);

        DialogueView busy = dialogueService.talk(characterId, "OWNER");
        assertThat(busy.node()).isEqualTo("OWNER_CHECK_IN");
        assertThat(busy.choices()).extracting(ChoiceView::text).containsExactly("Still working on it.");
        assertThat(dialogueService.answer(characterId, "OWNER", "OWNER_CHECK_IN", 0).node())
                .isEqualTo("OWNER_GET_TO_WORK");

        GameLog fight = new GameLog();
        events.publishEvent(new EnemyDefeatedEvent(characterId, "BUFF_DOGE", "Buff Doge", 100, fight));
        assertThat(fight.lines()).contains("Quest progress: Never Skip Leg Day 1/1.",
                "Quest ready: Never Skip Leg Day. Report back to Owner Doge in Tower Office.");
        assertThat(fight.lines()).noneMatch(line -> line.startsWith("QUEST COMPLETE"));
        assertThat(legDay()).isEqualTo(QuestStatus.READY);

        DialogueView checkIn = dialogueService.talk(characterId, "OWNER");
        assertThat(checkIn.choices()).extracting(ChoiceView::index, ChoiceView::text)
                .containsExactly(tuple(1, "Problem solved!"));
        int gold = cheems().getGold();

        DialogueView thanks = dialogueService.answer(characterId, "OWNER", "OWNER_CHECK_IN", 1);
        assertThat(thanks.node()).isEqualTo("OWNER_THANKS");
        assertThat(thanks.log()).containsExactly(
                "QUEST COMPLETE! Never Skip Leg Day. Much hero. Very reward.",
                "Cheems gains 150 EXP.",
                "Cheems receives 150 gold.",
                "Cheems receives Gym Card (RARE).");
        assertThat(cheems().getGold()).isEqualTo(gold + 150);
        assertThat(cheems().itemCodes()).contains("GYM_CARD");
        assertThat(legDay()).isEqualTo(QuestStatus.COMPLETED);

        DialogueView regular = dialogueService.talk(characterId, "OWNER");
        assertThat(regular.node()).isEqualTo("OWNER_REGULAR");
        assertThat(regular.choices()).extracting(ChoiceView::text).containsExactly("Sure, have a nice day.");
        DialogueView bye = dialogueService.answer(characterId, "OWNER", "OWNER_REGULAR", 0);
        assertThat(bye.ended()).isTrue();
        assertThat(bye.node()).isNull();
    }

    @Test
    void regularGreetingIsPickedAtRandom() {
        readyForLegDay();
        dialogueService.answer(characterId, "OWNER", "OWNER_GREETING", 1);
        events.publishEvent(new EnemyDefeatedEvent(characterId, "BUFF_DOGE", "Buff Doge", 100, new GameLog()));
        dialogueService.answer(characterId, "OWNER", "OWNER_CHECK_IN", 1);

        rng.set(0.1);
        assertThat(dialogueService.talk(characterId, "OWNER").line()).startsWith("Too much of this");
        rng.set(0.9);
        assertThat(dialogueService.talk(characterId, "OWNER").line()).startsWith("DOGE COIN IS DOWN AGAIN");
    }

    @Test
    void ownerOnlyTalksInHisOffice() {
        cheems().moveTo(locations.findById("BUFF_DOGE_RECEPTION").orElseThrow());

        assertThatThrownBy(() -> dialogueService.talk(characterId, "OWNER"))
                .isInstanceOf(GameRuleException.class)
                .hasMessage("Owner Doge is in Tower Office. Much far.");
    }
}
