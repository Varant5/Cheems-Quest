package com.cheemsquest.engine.model;

import java.util.Objects;

public record StatusEffect(StatusType type, int turns, int power) {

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

    public static StatusEffect burn(int turns, int damagePerTurn) {
        return new StatusEffect(StatusType.BURN, turns, damagePerTurn);
    }

    public static StatusEffect wet(int turns) {
        return new StatusEffect(StatusType.WET, turns, 0);
    }

    public static StatusEffect slow(int turns, int dodgeCutPercent) {
        return new StatusEffect(StatusType.SLOW, turns, percent(dodgeCutPercent));
    }

    public static StatusEffect shocked(int turns, int skipChancePercent) {
        return new StatusEffect(StatusType.SHOCKED, turns, percent(skipChancePercent));
    }

    public static StatusEffect armorShred(int turns, int defenseCutPercent) {
        return new StatusEffect(StatusType.ARMOR_SHRED, turns, percent(defenseCutPercent));
    }

    public static StatusEffect melted(int turns, int resistanceCutPercent) {
        return new StatusEffect(StatusType.MELTED, turns, percent(resistanceCutPercent));
    }

    public static StatusEffect hidden(int turns, int dodgeBonusPercent) {
        return new StatusEffect(StatusType.HIDDEN, turns, percent(dodgeBonusPercent));
    }

    public static StatusEffect protectedBy(int turns, int damageCutPercent) {
        return new StatusEffect(StatusType.PROTECTED, turns, percent(damageCutPercent));
    }

    public static StatusEffect reflect(int turns, int reflectPercent) {
        return new StatusEffect(StatusType.REFLECT, turns, percent(reflectPercent));
    }

    public static StatusEffect rage(int turns, int damageBonusPercent) {
        return new StatusEffect(StatusType.RAGE, turns, damageBonusPercent);
    }

    public static StatusEffect haste(int doubleTurns) {
        if (doubleTurns <= 0) {
            throw new IllegalArgumentException("haste needs at least one double turn, got " + doubleTurns);
        }
        return new StatusEffect(StatusType.HASTE, 1, doubleTurns);
    }

    public static StatusEffect bonusAction() {
        return new StatusEffect(StatusType.BONUS_ACTION, 1, 0);
    }

    private static int percent(int value) {
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException("percent must be in [0, 100], got " + value);
        }
        return value;
    }

    StatusEffect merge(StatusEffect added) {
        int turns = Math.max(this.turns, added.turns);
        if (type.maxStacks() > 1) {
            return new StatusEffect(type, turns, Math.min(power + added.power, added.power * type.maxStacks()));
        }
        return new StatusEffect(type, turns, Math.max(power, added.power));
    }
}
