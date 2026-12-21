package com.cheemsquest.persistence;

import com.cheemsquest.engine.dialogue.QuestTopic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Optional;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuestDialogue {

    @Column(name = "ask_text")
    private String ask;

    @Column(name = "offer_text")
    private String offer;

    @Column(name = "too_weak_text")
    private String tooWeak;

    @Column(name = "in_progress_text")
    private String inProgress;

    @Column(name = "thanks_text")
    private String thanks;

    public Optional<String> line(QuestTopic topic) {
        return Optional.ofNullable(switch (topic) {
            case TOO_WEAK -> tooWeak;
            case OFFER -> offer;
            case IN_PROGRESS -> inProgress;
            case THANKS -> thanks;
        });
    }
}
