package com.cheemsquest.engine.attribute;

public enum Element {
    FIRE("Fire"),
    WATER("Water"),
    EARTH("Earth"),
    LIGHTNING("Lightning");

    private final String displayName;

    Element(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
