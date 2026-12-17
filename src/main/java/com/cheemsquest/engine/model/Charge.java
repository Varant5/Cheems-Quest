package com.cheemsquest.engine.model;

import java.util.Objects;

public record Charge(String skill, int stage, int stored) {

    public Charge {
        Objects.requireNonNull(skill, "skill");
        if (stage <= 0) {
            throw new IllegalArgumentException("charge stage must be positive, got " + stage);
        }
        if (stored < 0) {
            throw new IllegalArgumentException("stored damage cannot be negative, got " + stored);
        }
    }

    public static Charge start(String skill) {
        return new Charge(skill, 1, 0);
    }

    public Charge next() {
        return new Charge(skill, stage + 1, stored);
    }

    public Charge absorb(int damage) {
        return new Charge(skill, stage, stored + damage);
    }
}
