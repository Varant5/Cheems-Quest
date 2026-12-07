package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.skill.SkillType;

import java.util.Arrays;
import java.util.Optional;

public enum Talent {
    BONK("Bonk"),
    BITE("Bite"),
    BONKING_SPIN("Bonking Spin"),
    STUNNING_RESPECT("Stunning Respect"),
    STONKS("Stonks"),
    BUFF_PAWS("Buff Paws", PassiveEffect.STRENGTH, 1),
    THICC_FUR("Thicc Fur", PassiveEffect.DEFENSE, 2),
    EXTRA_CHONK("Extra Chonk", PassiveEffect.VITALITY, 2),
    SUCH_WEALTH("Such Wealth", PassiveEffect.GOLD_PERCENT, 10),
    CRITICAL_BORK("Critical Bork", PassiveEffect.CRIT_PERCENT, 5),
    BIG_BRAIN("Big Brain", PassiveEffect.EXPERIENCE_PERCENT, 5);

    private final String displayName;
    private final Passive passive;

    Talent(String displayName) {
        this.displayName = displayName;
        this.passive = null;
    }

    Talent(String displayName, PassiveEffect effect, int amount) {
        this.displayName = displayName;
        this.passive = new Passive(effect, amount);
    }

    public static Optional<Talent> forSkill(SkillType skill) {
        return Arrays.stream(values())
                .filter(talent -> talent.isActive() && talent.name().equals(skill.name()))
                .findFirst();
    }

    public String displayName() {
        return displayName;
    }

    public Optional<Passive> passive() {
        return Optional.ofNullable(passive);
    }

    public boolean isActive() {
        return passive == null;
    }
}
