package com.cheemsquest.engine.model;

public enum StatusType {
    POISON(true),
    STUN(true),
    DROWSY(true),
    BLIND(false),
    BLEED(true),
    VULNERABLE(false),
    SHADES(true),
    PUMPED(false),
    ROBBED(false);

    private final boolean wearsOff;

    StatusType(boolean wearsOff) {
        this.wearsOff = wearsOff;
    }

    public boolean wearsOff() {
        return wearsOff;
    }
}
