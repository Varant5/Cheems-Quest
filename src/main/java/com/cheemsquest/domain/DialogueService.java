package com.cheemsquest.domain;

import com.cheemsquest.domain.DialogueView.ChoiceView;
import com.cheemsquest.engine.dialogue.DialogueAction;
import com.cheemsquest.engine.dialogue.QuestTopic;
import com.cheemsquest.engine.quest.QuestCondition;
import com.cheemsquest.engine.quest.QuestStatus;
import com.cheemsquest.persistence.DialogueChoice;
import com.cheemsquest.persistence.DialogueNode;
import com.cheemsquest.persistence.DialogueNodeRepository;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.Npc;
import com.cheemsquest.persistence.NpcRepository;
import com.cheemsquest.persistence.Quest;
import com.cheemsquest.persistence.QuestDialogue;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.random.RandomGenerator;

@Service
@RequiredArgsConstructor
public class DialogueService {

    private final NpcRepository npcs;
    private final DialogueNodeRepository nodes;
    private final GameCharacterRepository characters;
    private final QuestService questService;
    private final EncounterService encounterService;
    private final DungeonService dungeonService;
    private final RandomGenerator rng;

    @Transactional
    public DialogueView talk(UUID characterId, String npcCode) {
        GameCharacter character = load(characterId);
        Npc npc = approach(character, npcCode);
        Map<String, QuestStatus> statuses = questService.statuses(character);
        DialogueNode greeting = nodes.findByNpcCodeAndEntryOrderNotNullOrderByEntryOrder(npc.getCode()).stream()
                .filter(node -> holds(node.getQuestState(), node.getQuestCode(), statuses))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(npc.getCode() + " has nothing to say"));
        return view(npc, greeting, statuses, List.of());
    }

    @Transactional
    public DialogueView answer(UUID characterId, String npcCode, String nodeCode, int choiceIndex) {
        GameCharacter character = load(characterId);
        Npc npc = approach(character, npcCode);
        DialogueNode node = nodes.findById(nodeCode)
                .filter(candidate -> candidate.getNpcCode().equals(npc.getCode()))
                .orElseThrow(() -> new NotFoundException(npc.getName() + " never said " + nodeCode));
        Reply reply = replies(npc, node, questService.statuses(character)).stream()
                .filter(candidate -> candidate.index() == choiceIndex)
                .findFirst()
                .orElseThrow(() -> new GameRuleException(
                        npc.getName() + " looks confused. That answer makes no sense right now."));

        GameLog log = new GameLog();
        reply.action().ifPresent(action -> {
            switch (action) {
                case START_QUEST -> questService.startFor(character, reply.questCode(), log);
                case COMPLETE_QUEST -> questService.turnIn(character, reply.questCode(), log);
            }
        });
        if (reply.npcLine() != null) {
            return new DialogueView(npc.getCode(), npc.getName(), reply.next(), reply.npcLine(), List.of(), true,
                    log.lines());
        }
        if (reply.next() == null) {
            return new DialogueView(npc.getCode(), npc.getName(), null, null, List.of(), true, log.lines());
        }
        DialogueNode next = nodes.findById(reply.next())
                .orElseThrow(() -> new IllegalStateException("Dialogue node " + reply.next() + " is missing"));
        return view(npc, next, questService.statuses(character), log.lines());
    }

    private DialogueView view(Npc npc, DialogueNode node, Map<String, QuestStatus> statuses, List<String> log) {
        List<String> lines = node.getLines();
        String line = lines.get(Math.min((int) (rng.nextDouble() * lines.size()), lines.size() - 1));
        List<ChoiceView> choices = replies(npc, node, statuses).stream()
                .map(reply -> new ChoiceView(reply.index(), reply.text()))
                .toList();
        return new DialogueView(npc.getCode(), npc.getName(), node.getCode(), line, choices, choices.isEmpty(), log);
    }

    private static List<Reply> replies(Npc npc, DialogueNode node, Map<String, QuestStatus> statuses) {
        List<DialogueChoice> choices = node.getChoices();
        List<Reply> replies = new ArrayList<>();
        if (node.getEntryOrder() != null) {
            List<Quest> offered = npc.getQuests();
            for (int index = 0; index < offered.size(); index++) {
                questReply(choices.size() + index, offered.get(index), statuses).ifPresent(replies::add);
            }
        }
        for (int index = 0; index < choices.size(); index++) {
            DialogueChoice choice = choices.get(index);
            if (holds(choice.getQuestState(), choice.getQuestCode(), statuses)) {
                replies.add(new Reply(index, choice.getText(), choice.action().orElse(null), choice.getQuestCode(),
                        choice.nextNodeCode().orElse(null), null));
            }
        }
        return replies;
    }

    private static Optional<Reply> questReply(int index, Quest quest, Map<String, QuestStatus> statuses) {
        Optional<QuestDialogue> dialogue = quest.dialogue();
        if (dialogue.isEmpty()) {
            return Optional.empty();
        }
        boolean prerequisiteMet = quest.prerequisite()
                .map(required -> statuses.get(required.getCode()) == QuestStatus.COMPLETED)
                .orElse(true);
        return QuestTopic.of(statuses.get(quest.getCode()), prerequisiteMet)
                .flatMap(topic -> dialogue.get().line(topic).map(line -> new Reply(index,
                        prompt(topic, quest, dialogue.get()), topic.action().orElse(null), quest.getCode(),
                        quest.getCode() + "." + topic, line)));
    }

    private static String prompt(QuestTopic topic, Quest quest, QuestDialogue dialogue) {
        return switch (topic) {
            case TOO_WEAK, OFFER -> dialogue.getAsk();
            case IN_PROGRESS -> "Still working on " + quest.getName() + ".";
            case THANKS -> quest.getName() + ": done!";
        };
    }

    private Npc approach(GameCharacter character, String npcCode) {
        Npc npc = npcs.findById(npcCode)
                .orElseThrow(() -> new NotFoundException("NPC " + npcCode + " not found"));
        if (!npc.getLocation().getCode().equals(character.getLocation().getCode())) {
            throw new GameRuleException(npc.getName() + " is in " + npc.getLocation().getName() + ". Much far.");
        }
        encounterService.findActive(character.getId()).ifPresent(active -> {
            throw new GameRuleException("No time for chit-chat. " + EncounterView.from(active).enemyNames()
                    + " wants to bonk you.");
        });
        dungeonService.findActive(character.getId()).ifPresent(run -> {
            throw new GameRuleException(character.getName() + " is deep in " + run.getDungeon().getName() + ".");
        });
        return npc;
    }

    private static boolean holds(QuestCondition condition, String questCode, Map<String, QuestStatus> statuses) {
        return condition == null || condition.matches(statuses.getOrDefault(questCode, QuestStatus.LOCKED));
    }

    private GameCharacter load(UUID characterId) {
        return characters.findById(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " not found"));
    }

    private record Reply(int index, String text, DialogueAction questAction, String questCode, String next,
                         String npcLine) {

        Optional<DialogueAction> action() {
            return Optional.ofNullable(questAction);
        }
    }
}
