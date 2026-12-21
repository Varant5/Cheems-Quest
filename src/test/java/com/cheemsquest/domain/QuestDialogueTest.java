package com.cheemsquest.domain;

import com.cheemsquest.TestRandomConfiguration;
import com.cheemsquest.TestRandomConfiguration.SettableRandom;
import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.domain.DialogueView.ChoiceView;
import com.cheemsquest.domain.NpcView.QuestMarker;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

@SpringBootTest
@Transactional
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class QuestDialogueTest {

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
    private JdbcTemplate jdbc;

    @Autowired
    private SettableRandom rng;

    private UUID characterId;

    @BeforeEach
    void neighborWithTwoChores() {
        rng.reset();
        jdbc.update("insert into npc (code, name, location_code, x, y) values "
                + "('TEST_NEIGHBOR', 'Test Neighbor', 'BUFF_DOGE_OFFICE', 30, 60)");
        jdbc.update("insert into quest (code, name, description, objective_type, target_enemy_code, required_amount, "
                + "reward_exp, reward_gold, prerequisite_code, required_level, giver_npc_code, ask_text, offer_text, "
                + "too_weak_text, in_progress_text, thanks_text) values "
                + "('TEST_CHORE', 'Much Chore', 'Bonk two Karens.', 'DEFEAT_ENEMY', 'KAREN_DOGE', 2, 40, 25, null, 3, "
                + "'TEST_NEIGHBOR', 'Need a paw?', 'Bonk two Karens for me.', 'Too smol. Come back at level 3.', "
                + "'The Karens are still loud.', 'Such quiet. Thanks.'), "
                + "('TEST_SEQUEL', 'Much Sequel', 'Bonk one more.', 'DEFEAT_ENEMY', 'KAREN_DOGE', 1, 10, 0, "
                + "'TEST_CHORE', null, 'TEST_NEIGHBOR', 'Anything else?', 'One more Karen.', null, "
                + "'Still one Karen.', 'Perfect.')");
        jdbc.update("insert into dialogue_node (code, npc_code, entry_order, quest_code, quest_state) values "
                + "('TEST_NEIGHBOR_HELLO', 'TEST_NEIGHBOR', 1, null, null)");
        jdbc.update("insert into dialogue_line (node_code, position, text) values "
                + "('TEST_NEIGHBOR_HELLO', 0, 'Oh, hi neighbor.')");
        jdbc.update("insert into dialogue_choice (node_code, position, text, quest_code, quest_state, action, "
                + "next_node_code) values ('TEST_NEIGHBOR_HELLO', 0, 'Bye.', null, null, null, null)");

        PlayerView player = authService.register("neighbor_fan", "much-secret-very-safe");
        characterId = characterService.create(player.id(), "Cheems", CharacterClass.WARRIOR).id();
        cheems().moveTo(locations.findById("BUFF_DOGE_OFFICE").orElseThrow());
    }

    private GameCharacter cheems() {
        return characters.findById(characterId).orElseThrow();
    }

    private QuestStatus status(String questCode) {
        return questService.statuses(cheems()).get(questCode);
    }

    private QuestMarker marker() {
        return characterService.get(characterId).location().npcs().stream()
                .filter(npc -> npc.code().equals("TEST_NEIGHBOR"))
                .findFirst().orElseThrow()
                .questMarker();
    }

    private void bonkKaren() {
        events.publishEvent(new EnemyDefeatedEvent(characterId, "KAREN_DOGE", "Wild Karen Doge", 20, new GameLog()));
    }

    @Test
    void weakCheemsIsToldToComeBackLater() {
        DialogueView greeting = dialogueService.talk(characterId, "TEST_NEIGHBOR");

        assertThat(greeting.choices()).extracting(ChoiceView::index, ChoiceView::text).containsExactly(
                tuple(1, "Need a paw?"),
                tuple(0, "Bye."));
        assertThat(marker()).isNull();

        DialogueView reply = dialogueService.answer(characterId, "TEST_NEIGHBOR", "TEST_NEIGHBOR_HELLO", 1);
        assertThat(reply.node()).isEqualTo("TEST_CHORE.TOO_WEAK");
        assertThat(reply.line()).isEqualTo("Too smol. Come back at level 3.");
        assertThat(reply.ended()).isTrue();
        assertThat(reply.log()).isEmpty();
        assertThat(status("TEST_CHORE")).isEqualTo(QuestStatus.LOCKED);
    }

    @Test
    void neighborGivesTheChoreAndTakesItBack() {
        cheems().gainExperience(150);
        assertThat(marker()).isEqualTo(QuestMarker.OFFER);

        DialogueView offer = dialogueService.answer(characterId, "TEST_NEIGHBOR", "TEST_NEIGHBOR_HELLO", 1);
        assertThat(offer.node()).isEqualTo("TEST_CHORE.OFFER");
        assertThat(offer.line()).isEqualTo("Bonk two Karens for me.");
        assertThat(offer.log()).containsExactly("Quest accepted: Much Chore. Much determination.");
        assertThat(status("TEST_CHORE")).isEqualTo(QuestStatus.ACTIVE);
        assertThat(marker()).isNull();

        assertThat(dialogueService.talk(characterId, "TEST_NEIGHBOR").choices())
                .extracting(ChoiceView::index, ChoiceView::text)
                .containsExactly(tuple(1, "Still working on Much Chore."), tuple(0, "Bye."));
        assertThat(dialogueService.answer(characterId, "TEST_NEIGHBOR", "TEST_NEIGHBOR_HELLO", 1).line())
                .isEqualTo("The Karens are still loud.");

        bonkKaren();
        bonkKaren();
        assertThat(status("TEST_CHORE")).isEqualTo(QuestStatus.READY);
        assertThat(marker()).isEqualTo(QuestMarker.TURN_IN);
        assertThat(dialogueService.talk(characterId, "TEST_NEIGHBOR").choices())
                .extracting(ChoiceView::text)
                .containsExactly("Much Chore: done!", "Bye.");
        int gold = cheems().getGold();

        DialogueView thanks = dialogueService.answer(characterId, "TEST_NEIGHBOR", "TEST_NEIGHBOR_HELLO", 1);
        assertThat(thanks.line()).isEqualTo("Such quiet. Thanks.");
        assertThat(thanks.log()).startsWith("QUEST COMPLETE! Much Chore. Much hero. Very reward.");
        assertThat(cheems().getGold()).isEqualTo(gold + 25);
        assertThat(status("TEST_CHORE")).isEqualTo(QuestStatus.COMPLETED);

        assertThat(marker()).isEqualTo(QuestMarker.OFFER);
        assertThat(dialogueService.talk(characterId, "TEST_NEIGHBOR").choices())
                .extracting(ChoiceView::index, ChoiceView::text)
                .containsExactly(tuple(2, "Anything else?"), tuple(0, "Bye."));
    }

    @Test
    void aSequelStaysSecretUntilTheFirstChoreIsDone() {
        assertThat(dialogueService.talk(characterId, "TEST_NEIGHBOR").choices())
                .extracting(ChoiceView::text)
                .doesNotContain("Anything else?");
        assertThatThrownBy(() -> dialogueService.answer(characterId, "TEST_NEIGHBOR", "TEST_NEIGHBOR_HELLO", 2))
                .isInstanceOf(GameRuleException.class)
                .hasMessage("Test Neighbor looks confused. That answer makes no sense right now.");
    }

    @Test
    void questLinesCannotBeAnsweredLikeNodes() {
        cheems().gainExperience(150);
        dialogueService.answer(characterId, "TEST_NEIGHBOR", "TEST_NEIGHBOR_HELLO", 1);

        assertThatThrownBy(() -> dialogueService.answer(characterId, "TEST_NEIGHBOR", "TEST_CHORE.OFFER", 0))
                .isInstanceOf(NotFoundException.class);
    }
}
