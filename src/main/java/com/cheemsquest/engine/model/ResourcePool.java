package com.cheemsquest.engine.model;

import java.util.Objects;

public record ResourcePool(ResourceType type, int max, int regenPerTurn) {

    public ResourcePool {
        Objects.requireNonNull(type, "type");
        if (max <= 0) {
            throw new IllegalArgumentException("resource pool must hold something, got " + max);
        }
        if (regenPerTurn < 0 || regenPerTurn > max) {
            throw new IllegalArgumentException("regen must be in [0, " + max + "], got " + regenPerTurn);
        }
    }

    public static ResourcePool mana(int max, int regenPerTurn) {
        return new ResourcePool(ResourceType.MANA, max, regenPerTurn);
    }

    public static ResourcePool stamina(int max, int regenPerTurn) {
        return new ResourcePool(ResourceType.STAMINA, max, regenPerTurn);
    }
}
