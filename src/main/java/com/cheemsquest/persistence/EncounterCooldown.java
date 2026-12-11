package com.cheemsquest.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EncounterCooldown {

    @Column(nullable = false)
    private int combatant;

    @Column(nullable = false, length = 32)
    private String skill;

    @Column(nullable = false)
    private int turns;

    EncounterCooldown(int combatant, String skill, int turns) {
        this.combatant = combatant;
        this.skill = skill;
        this.turns = turns;
    }
}
