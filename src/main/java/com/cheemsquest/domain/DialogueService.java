package com.cheemsquest.domain;

import com.cheemsquest.domain.DialogueView.ChoiceView;
import com.cheemsquest.engine.quest.QuestCondition;
import com.cheemsquest.engine.quest.QuestStatus;
import com.cheemsquest.persistence.DialogueChoice;
import com.cheemsquest.persistence.DialogueNode;
import com.cheemsquest.persistence.DialogueNodeRepository;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.Npc;
import com.cheemsquest.persistence.NpcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
        List<DialogueChoice> choices = node.getChoices();
        DialogueChoice choice = choiceIndex >= 0 && choiceIndex < choices.size() ? choices.get(choiceIndex) : null;
        if (choice == null || !holds(choice.getQuestState(), choice.getQuestCode(), questService.statuses(character))) {
            throw new GameRuleException(npc.getName() + " looks confused. That answer makes no sense right now.");
        }

        GameLog log = new GameLog();
        choice.action().ifPresent(action -> {
            switch (action) {
                case START_QUEST -> questService.startFor(character, choice.getQuestCode(), log);
                case COMPLETE_QUEST -> questService.turnIn(character, choice.getQuestCode(), log);
            }
        });
        if (choice.nextNodeCode().isEmpty()) {
            return new DialogueView(npc.getCode(), npc.getName(), null, null, List.of(), true, log.lines());
        }
        String nextCode = choice.nextNodeCode().get();
        DialogueNode next = nodes.findById(nextCode)
                .orElseThrow(() -> new IllegalStateException("Dialogue node " + nextCode + " is missing"));
        return view(npc, next, questService.statuses(character), log.lines());
    }

    private DialogueView view(Npc npc, DialogueNode node, Map<String, QuestStatus> statuses, List<String> log) {
        List<String> lines = node.getLines();
        String line = lines.get(Math.min((int) (rng.nextDouble() * lines.size()), lines.size() - 1));
        List<ChoiceView> choices = new ArrayList<>();
        for (int index = 0; index < node.getChoices().size(); index++) {
            DialogueChoice choice = node.getChoices().get(index);
            if (holds(choice.getQuestState(), choice.getQuestCode(), statuses)) {
                choices.add(new ChoiceView(index, choice.getText()));
            }
        }
        return new DialogueView(npc.getCode(), npc.getName(), node.getCode(), line, choices, choices.isEmpty(), log);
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
}
