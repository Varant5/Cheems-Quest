package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;

import java.util.Optional;

public enum Reaction {
    SHOCK("Shock", 1.0),
    QUENCH("Quench", 0.7),
    MUD("Mud", 1.0),
    MAGMA("Magma", 1.5),
    BLUE_FLAME("Blue Flame", 1.0),
    ISOLATION("Isolation", 0.5);

    public static final int SHOCK_PERCENT = 20;
    public static final int BOSS_SHOCK_PERCENT = 5;
    static final int MUD_TURNS = 2;
    static final int MUD_DODGE_CUT = 60;
    static final int MAGMA_TURNS = 2;
    static final int MAGMA_MELT = 30;
    static final int BLUE_FLAME_TURNS = 2;
    static final int BLUE_FLAME_CAP_DIVISOR = 4;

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
        return Optional.ofNullable(switch (element) {
            case LIGHTNING -> target.has(StatusType.SLOW) ? ISOLATION : target.has(StatusType.WET) ? SHOCK : null;
            case WATER -> target.has(StatusType.BURN) ? QUENCH : null;
            case EARTH -> target.has(StatusType.WET) ? MUD : target.has(StatusType.BURN) ? MAGMA : null;
            case FIRE -> target.has(StatusType.BURN) ? BLUE_FLAME : null;
        });
    }

    public static int shockDamage(Combatant target) {
        int percent = target.isBoss() ? BOSS_SHOCK_PERCENT : SHOCK_PERCENT;
        return Math.max(1, target.getStats().maxHp() * percent / 100);
    }

    void unfold(Combatant user, Combatant target) {
        switch (this) {
            case QUENCH -> target.cure(StatusType.BURN);
            case MUD -> {
                target.cure(StatusType.WET);
                target.afflict(StatusEffect.slow(MUD_TURNS, MUD_DODGE_CUT));
            }
            case MAGMA -> {
                target.afflict(StatusEffect.burn(MAGMA_TURNS, target.power(StatusType.BURN)));
                target.afflict(StatusEffect.melted(MAGMA_TURNS, MAGMA_MELT));
            }
            case BLUE_FLAME -> {
                int cap = Math.max(1, user.getStats().magicAttack() / BLUE_FLAME_CAP_DIVISOR);
                int doubled = Math.min(target.power(StatusType.BURN) * 2, Math.max(cap, target.power(StatusType.BURN)));
                target.cure(StatusType.BURN);
                target.afflict(StatusEffect.burn(BLUE_FLAME_TURNS, doubled));
            }
            case SHOCK, ISOLATION -> {
            }
        }
    }
}
