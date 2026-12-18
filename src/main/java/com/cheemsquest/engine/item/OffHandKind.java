package com.cheemsquest.engine.item;

public enum OffHandKind {
    SHIELD("Shield"),
    TOME("Tome"),
    ORB("Orb"),
    DAGGER("Dagger"),
    HIDDEN_BLADE("Hidden blade");

    private final String displayName;

    OffHandKind(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public boolean isBlade() {
        return this == DAGGER || this == HIDDEN_BLADE;
    }
}
