package com.cheemsquest.engine.model;

public enum ResourceType {
    MANA("Mana"),
    STAMINA("Stamina");

    private final String displayName;

    ResourceType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
