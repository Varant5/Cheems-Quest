package com.cheemsquest.engine.attribute;

public record Attributes(int strength, int agility, int intelligence, int vitality, int luck) {

    public static final Attributes ZERO = new Attributes(0, 0, 0, 0, 0);

    public Attributes {
        if (strength < 0 || agility < 0 || intelligence < 0 || vitality < 0 || luck < 0) {
            throw new IllegalArgumentException("attributes cannot be negative");
        }
    }

    public int get(Attribute attribute) {
        return switch (attribute) {
            case STRENGTH -> strength;
            case AGILITY -> agility;
            case INTELLIGENCE -> intelligence;
            case VITALITY -> vitality;
            case LUCK -> luck;
        };
    }

    public Attributes plus(Attributes other) {
        return new Attributes(
                strength + other.strength,
                agility + other.agility,
                intelligence + other.intelligence,
                vitality + other.vitality,
                luck + other.luck);
    }

    public Attributes plus(Attribute attribute, int amount) {
        return switch (attribute) {
            case STRENGTH -> new Attributes(strength + amount, agility, intelligence, vitality, luck);
            case AGILITY -> new Attributes(strength, agility + amount, intelligence, vitality, luck);
            case INTELLIGENCE -> new Attributes(strength, agility, intelligence + amount, vitality, luck);
            case VITALITY -> new Attributes(strength, agility, intelligence, vitality + amount, luck);
            case LUCK -> new Attributes(strength, agility, intelligence, vitality, luck + amount);
        };
    }

    public int total() {
        return strength + agility + intelligence + vitality + luck;
    }
}
