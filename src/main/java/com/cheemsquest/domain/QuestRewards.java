package com.cheemsquest.domain;

import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.Quest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class QuestRewards {

    private final ItemRewards itemRewards;

    void grant(GameCharacter character, Quest quest, GameLog log) {
        log.add("QUEST COMPLETE! " + quest.getName() + ". Much hero. Very reward.");
        Rewards.grantExperience(character, quest.getRewardExp(), log);
        if (quest.getRewardGold() > 0) {
            character.addGold(quest.getRewardGold());
            log.add(character.getName() + " receives " + quest.getRewardGold() + " gold.");
        }
        quest.rewardItem().ifPresent(item -> itemRewards.grant(character, item,
                character.getName() + " receives " + item.getName() + " (" + item.getRarity() + ").", log));
    }
}
