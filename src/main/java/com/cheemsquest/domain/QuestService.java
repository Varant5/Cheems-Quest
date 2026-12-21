package com.cheemsquest.domain;

import com.cheemsquest.engine.quest.QuestStatus;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.Npc;
import com.cheemsquest.persistence.Quest;
import com.cheemsquest.persistence.QuestProgress;
import com.cheemsquest.persistence.QuestProgressRepository;
import com.cheemsquest.persistence.QuestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestService {

    private final QuestRepository quests;
    private final QuestProgressRepository progresses;
    private final GameCharacterRepository characters;
    private final QuestRewards questRewards;

    @Transactional(readOnly = true)
    public List<QuestView> list(UUID characterId) {
        GameCharacter character = load(characterId);
        Map<String, QuestProgress> progressByQuest = progressByQuest(characterId);
        QuestCodes codes = QuestCodes.of(List.copyOf(progressByQuest.values()));

        return quests.findAll(Sort.by("code")).stream()
                .map(quest -> {
                    QuestProgress progress = progressByQuest.get(quest.getCode());
                    return progress != null
                            ? QuestView.from(progress)
                            : QuestView.of(quest, codes.statusOf(quest, character.getLevel()));
                })
                .toList();
    }

    @Transactional
    public QuestView accept(UUID characterId, String questCode) {
        GameCharacter character = load(characterId);
        Quest quest = find(questCode);
        Optional<Npc> giver = quest.giver();
        if (giver.isPresent() && !progressByQuest(characterId).containsKey(questCode)) {
            throw new GameRuleException("Quest " + quest.getName() + " is given by " + giver.get().getName()
                    + " in " + giver.get().getLocation().getName() + ". Much talk first.");
        }
        return QuestView.from(start(character, quest));
    }

    Map<String, QuestStatus> statuses(GameCharacter character) {
        QuestCodes codes = QuestCodes.of(progresses.findByCharacterId(character.getId()));
        Map<String, QuestStatus> statuses = new HashMap<>();
        for (Quest quest : quests.findAll()) {
            statuses.put(quest.getCode(), codes.statusOf(quest, character.getLevel()));
        }
        return statuses;
    }

    void startFor(GameCharacter character, String questCode, GameLog log) {
        Quest quest = find(questCode);
        start(character, quest);
        log.add("Quest accepted: " + quest.getName() + ". Much determination.");
    }

    void turnIn(GameCharacter character, String questCode, GameLog log) {
        Quest quest = find(questCode);
        QuestProgress progress = progressByQuest(character.getId()).get(questCode);
        if (progress == null || progress.getStatus() != QuestStatus.READY) {
            throw new GameRuleException("Quest " + quest.getName() + " is not done yet. Such hurry.");
        }
        progress.turnIn();
        questRewards.grant(character, quest, log);
    }

    private QuestProgress start(GameCharacter character, Quest quest) {
        QuestCodes codes = QuestCodes.of(progresses.findByCharacterId(character.getId()));
        if (codes.started().contains(quest.getCode())) {
            throw new GameRuleException("Quest " + quest.getName() + " was already accepted. Such eager.");
        }
        if (!codes.unlocks(quest)) {
            throw new GameRuleException("Quest " + quest.getName() + " is locked. Finish "
                    + quest.prerequisite().orElseThrow().getName() + " first. Such patience.");
        }
        Optional<Integer> level = quest.requiredLevel();
        if (level.isPresent() && character.getLevel() < level.get()) {
            throw new GameRuleException("Quest " + quest.getName() + " needs level " + level.get()
                    + ". Such weak. Very train.");
        }
        return progresses.save(new QuestProgress(character, quest));
    }

    private Map<String, QuestProgress> progressByQuest(UUID characterId) {
        return progresses.findByCharacterId(characterId).stream()
                .collect(Collectors.toMap(progress -> progress.getQuest().getCode(), Function.identity()));
    }

    private Quest find(String questCode) {
        return quests.findById(questCode)
                .orElseThrow(() -> new NotFoundException("Quest " + questCode + " not found"));
    }

    private GameCharacter load(UUID characterId) {
        return characters.findById(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " not found"));
    }
}
