package com.cheemsquest.domain;

import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.narration.Beat;
import com.cheemsquest.engine.narration.BeatType;
import com.cheemsquest.persistence.Encounter;

import java.util.List;

public record CombatEventView(BeatType type, String skill, int actor, Integer target, int amount, StatusType status,
                              Integer turns, String text, String reaction) {

    static List<CombatEventView> of(List<Beat> beats, Combatant player, List<Combatant> foes) {
        return beats.stream().map(beat -> of(beat, player, foes)).toList();
    }

    private static CombatEventView of(Beat beat, Combatant player, List<Combatant> foes) {
        return new CombatEventView(beat.type(), beat.skill(),
                position(beat.actor(), player, foes),
                beat.target() == null ? null : position(beat.target(), player, foes),
                beat.amount(),
                beat.status() == null ? null : beat.status().type(),
                beat.status() == null ? null : beat.status().turns(),
                beat.text(),
                beat.reaction());
    }

    private static int position(Combatant combatant, Combatant player, List<Combatant> foes) {
        if (combatant == player) {
            return Encounter.PLAYER;
        }
        for (int i = 0; i < foes.size(); i++) {
            if (foes.get(i) == combatant) {
                return i;
            }
        }
        throw new IllegalArgumentException(combatant.getName() + " is not part of this fight");
    }
}
