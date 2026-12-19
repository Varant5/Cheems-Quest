package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.List;
import java.util.Optional;

public enum Reaction {
    SHOCK("Shock", 1.0),
    STEAM("Steam", 0.7),
    MUD("Mud", 1.0),
    MAGMA("Magma", 1.5),
    BLUE_FLAME("Blue Flame", 1.0),
    ISOLATION("Isolation", 0.5),
    OVERLOAD("Overload", 1.3);

    public static final int SHOCK_PERCENT = 20;
    public static final int BOSS_SHOCK_PERCENT = 8;
    public static final int OVERLOAD_SPLASH_PERCENT = 25;
    static final int MUD_TURNS = 2;
    static final int MUD_DODGE_CUT = 60;
    static final int MAGMA_TURNS = 2;
    static final int MAGMA_MELT = 30;
    static final int BLUE_FLAME_TURNS = 2;
    static final int BLUE_FLAME_CAP_DIVISOR = 4;

    private static final List<StatusType> TRIGGERS =
            List.of(StatusType.SLOW, StatusType.WET, StatusType.BURN, StatusType.SHOCKED);

    private final String displayName;
    private final double damageFactor;

    Reaction(String displayName, double damageFactor) {
        this.displayName = displayName;
        this.damageFactor = damageFactor;
    }

    public String displayName() {
        return displayName;
    }

    public double damageFactor() {
        return damageFactor;
    }

    public static Optional<Reaction> between(Element element, Combatant target) {
        return TRIGGERS.stream()
                .filter(target::has)
                .map(status -> pair(element, elementOf(status)))
                .flatMap(Optional::stream)
                .findFirst();
    }

    static Element elementOf(StatusType status) {
        return switch (status) {
            case SLOW -> Element.EARTH;
            case WET -> Element.WATER;
            case BURN -> Element.FIRE;
            default -> Element.LIGHTNING;
        };
    }

    static Optional<Reaction> pair(Element first, Element second) {
        if (first == second) {
            return first == Element.FIRE ? Optional.of(BLUE_FLAME) : Optional.empty();
        }
        return Optional.ofNullable(switch (first.ordinal() < second.ordinal() ? first : second) {
            case FIRE -> switch (first == Element.FIRE ? second : first) {
                case WATER -> STEAM;
                case EARTH -> MAGMA;
                default -> OVERLOAD;
            };
            case WATER -> (first == Element.WATER ? second : first) == Element.EARTH ? MUD : SHOCK;
            default -> ISOLATION;
        });
    }

    public static int shockDamage(Combatant target) {
        int percent = target.isBoss() ? BOSS_SHOCK_PERCENT : SHOCK_PERCENT;
        return Math.max(1, target.getStats().maxHp() * percent / 100);
    }

    public static int shockDamage(Combatant target, int boostPercent) {
        return DamageFormula.boosted(shockDamage(target), boostPercent);
    }

    public static int overloadSplash(int damage) {
        return Math.max(1, damage * OVERLOAD_SPLASH_PERCENT / 100);
    }

    void unfold(Combatant user, Combatant target) {
        switch (this) {
            case SHOCK -> target.cure(StatusType.SHOCKED);
            case STEAM -> {
                target.cure(StatusType.BURN);
                target.cure(StatusType.WET);
                target.afflict(StatusEffect.blind());
            }
            case MUD -> {
                target.cure(StatusType.WET);
                target.afflict(StatusEffect.slow(MUD_TURNS, MUD_DODGE_CUT));
            }
            case MAGMA -> {
                if (target.power(StatusType.BURN) > 0) {
                    target.afflict(StatusEffect.burn(MAGMA_TURNS, target.power(StatusType.BURN)));
                }
                target.afflict(StatusEffect.melted(MAGMA_TURNS, MAGMA_MELT));
            }
            case BLUE_FLAME -> {
                int cap = Math.max(1, user.getStats().magicAttack() / BLUE_FLAME_CAP_DIVISOR);
                int doubled = Math.min(target.power(StatusType.BURN) * 2, Math.max(cap, target.power(StatusType.BURN)));
                target.cure(StatusType.BURN);
                target.afflict(StatusEffect.burn(BLUE_FLAME_TURNS, doubled));
            }
            case ISOLATION -> target.cure(StatusType.SHOCKED);
            case OVERLOAD -> {
                target.cure(StatusType.BURN);
                target.cure(StatusType.SHOCKED);
            }
        }
    }
}
