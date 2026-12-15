package com.cheemsquest.engine.model;

import java.util.Objects;

public record StatusEffect(StatusType type, int turns, int power) {

    public static final int MAX_BLEED_STACKS = 3;

    public StatusEffect {
        Objects.requireNonNull(type, "type");
        if (turns <= 0) {
            throw new IllegalArgumentException("status must last at least one turn, got " + turns);
        }
        if (power < 0) {
            throw new IllegalArgumentException("status power cannot be negative, got " + power);
        }
    }

    public static StatusEffect poison(int turns, int damagePerTurn) {
        return new StatusEffect(StatusType.POISON, turns, damagePerTurn);
    }

    public static StatusEffect stun(int turns) {
        return new StatusEffect(StatusType.STUN, turns, 0);
    }

    public static StatusEffect drowsy(int turns) {
        return new StatusEffect(StatusType.DROWSY, turns, 0);
    }

    public static StatusEffect blind() {
        return new StatusEffect(StatusType.BLIND, 1, 0);
    }

    public static StatusEffect bleed(int turns, int damagePerStack) {
        return new StatusEffect(StatusType.BLEED, turns, damagePerStack);
    }

    public static StatusEffect shades(int turns) {
        return new StatusEffect(StatusType.SHADES, turns, 0);
    }

    public static StatusEffect pumped(int bonusPercent) {
        return new StatusEffect(StatusType.PUMPED, 1, bonusPercent);
    }

    public static StatusEffect vulnerable() {
        return new StatusEffect(StatusType.VULNERABLE, 1, 0);
    }

    public static StatusEffect robbed() {
        return new StatusEffect(StatusType.ROBBED, 1, 0);
    }

    StatusEffect merge(StatusEffect added) {
        int turns = Math.max(this.turns, added.turns);
        if (type == StatusType.BLEED) {
            return new StatusEffect(type, turns, Math.min(power + added.power, added.power * MAX_BLEED_STACKS));
        }
        return new StatusEffect(type, turns, Math.max(power, added.power));
    }
}
