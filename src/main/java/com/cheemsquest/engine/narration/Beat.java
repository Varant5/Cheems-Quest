package com.cheemsquest.engine.narration;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;

import java.util.Objects;

public record Beat(BeatType type, Combatant actor, Combatant target, int amount, StatusEffect status, String text) {

    public Beat {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(actor, "actor");
        Objects.requireNonNull(text, "text");
    }

    static Beat of(BeatType type, Combatant actor, String text) {
        return new Beat(type, actor, null, 0, null, text);
    }

    static Beat on(BeatType type, Combatant actor, Combatant target, int amount, String text) {
        return new Beat(type, actor, target, amount, null, text);
    }
}
