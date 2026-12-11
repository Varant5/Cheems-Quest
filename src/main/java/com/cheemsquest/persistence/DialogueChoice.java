package com.cheemsquest.persistence;

import com.cheemsquest.engine.dialogue.DialogueAction;
import com.cheemsquest.engine.quest.QuestCondition;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Optional;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DialogueChoice {

    @Column(nullable = false)
    private String text;

    @Column(name = "quest_code")
    private String questCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "quest_state", length = 16)
    private QuestCondition questState;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private DialogueAction action;

    @Column(name = "next_node_code")
    private String nextNodeCode;

    public Optional<DialogueAction> action() {
        return Optional.ofNullable(action);
    }

    public Optional<String> nextNodeCode() {
        return Optional.ofNullable(nextNodeCode);
    }
}
