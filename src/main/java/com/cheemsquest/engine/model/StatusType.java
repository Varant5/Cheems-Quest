package com.cheemsquest.engine.model;

public enum StatusType {
    POISON(true, true, 1),
    STUN(true, true, 1),
    DROWSY(true, true, 1),
    BLIND(false, true, 1),
    BLEED(true, true, 3),
    VULNERABLE(false, true, 1),
    SHADES(true, false, 1),
    PUMPED(false, false, 1),
    ROBBED(false, false, 1),
    BURN(true, true, 1),
    WET(true, true, 1),
    SLOW(true, true, 1),
    SHOCKED(true, true, 1),
    ARMOR_SHRED(true, true, 1),
    MELTED(true, true, 1),
    HIDDEN(true, false, 1),
    PROTECTED(true, false, 1),
    REFLECT(true, false, 1),
    RAGE(true, false, 1),
    HASTE(false, false, 1),
    BONUS_ACTION(false, false, 1);

    private final boolean wearsOff;
    private final boolean debuff;
    private final int maxStacks;

    StatusType(boolean wearsOff, boolean debuff, int maxStacks) {
        this.wearsOff = wearsOff;
        this.debuff = debuff;
        this.maxStacks = maxStacks;
    }

    public boolean wearsOff() {
        return wearsOff;
    }

    public boolean isDebuff() {
        return debuff;
    }

    public int maxStacks() {
        return maxStacks;
    }
}
