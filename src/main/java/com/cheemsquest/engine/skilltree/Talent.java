package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.skill.SkillType;

import java.util.Arrays;
import java.util.Optional;

public enum Talent {
    BONK("Bonk", "reliable hit", "1.0x damage"),
    BITE("Bite", "strong, may miss", "1.6x damage, 30% miss"),
    BONKING_SPIN("Bonking Spin", "hits everyone", "0.6x damage to every enemy"),
    STUNNING_RESPECT("Stunning Respect", "shield bash, may stun", "0.5x damage, 60% stun"),
    STONKS("Stonks", "+10 gold on a kill", "0.8x damage, +10 gold on a kill"),
    BREAKTHROUGH("Breakthrough", "ignores armor, shreds it",
            "0.85x damage that ignores armor, then -30% armor for 2 turns"),
    RAGE("Rage", "+35% damage", "+35% damage for 3 turns"),
    DEMOLISHING_STRIKE("Demolishing Strike", "wind up, then crush",
            "Winds up for a turn, then 2.6x damage that ignores 30% armor"),
    REFLECTING("Reflecting", "block, then hit back",
            "Blocks 50% damage for a turn, then 0.5x damage plus 150% of what it took"),
    STAFF_HIT("Staff Hit", "bonk, +3 mana", "1.0x magic damage, gives back 3 mana on a hit", Talent.MAGE_SKILL_RANKS),
    FIRE_BREATH("Fire Breath", "burns", "1.2x fire damage, burning for 2 turns", Talent.MAGE_SKILL_RANKS),
    FLAME_CIRCLE("Flame Circle", "burns everyone", "0.45x fire damage to every enemy, burning for 1 turn",
            Talent.MAGE_SKILL_RANKS),
    WATER_SPLASH("Water Splash", "soaks", "1.0x water damage, wet for 2 turns", Talent.MAGE_SKILL_RANKS),
    STORM("Storm", "soaks everyone", "0.6x water damage to every enemy, wet for 2 turns", Talent.MAGE_SKILL_RANKS),
    EARTH_SPIKE("Earth Spike", "heavy, pierces", "1.4x earth damage that ignores 25% defense and resistance",
            Talent.MAGE_SKILL_RANKS),
    SAND_STORM("Sand Storm", "slows everyone", "0.5x earth damage to every enemy, -40% dodge for 2 turns",
            Talent.MAGE_SKILL_RANKS),
    EARTHQUAKE("Earthquake", "wind up, shake everyone",
            "Winds up for a turn, then 1.3x earth damage to every enemy, 40% stun each", Talent.MAGE_SKILL_RANKS),
    THUNDER_STRIKE("Thunder Strike", "big zap, may shock",
            "1.2x lightning damage, 30% chance to shock for 2 turns", Talent.MAGE_SKILL_RANKS),
    CHAIN_LIGHTNING("Chain Lightning", "jumps between foes",
            "1.0x lightning damage, then jumps to every other enemy at 70% of the last hit", Talent.MAGE_SKILL_RANKS),
    LIGHTNING_SPEED("Lightning Speed", "two actions, twice", "Two actions in each of the next 2 turns",
            Talent.MAGE_SKILL_RANKS),
    MANA_NAP("Mana Nap", "heals, refills mana",
            "Heals 25% of max HP and restores 40% mana, then too drowsy to nap next turn", 1),
    CLAW_SWIPE("Claw Swipe", "may cause bleeding", "1.0x damage, 30% chance to start a 2-turn bleed"),
    DOUBLE_TAP("Double Tap", "two quick stabs", "Two 0.75x stabs, each can crit"),
    FAST_ATTACK("Fast Attack", "act twice next turn", "0.7x damage, then two actions next turn"),
    IN_THE_SHADOW("In the Shadow", "hide, +30% dodge", "Hidden for 2 turns: +30% dodge, sets up sneaky attacks"),
    BACKSTAB("Backstab", "hurts the weakened",
            "1.0x damage, +0.35x per debuff on the target (up to 3), always crits from hiding"),
    TOXIC_FLASK("Toxic Flask", "poisons everyone", "0.3x damage to every enemy, poison for 3 turns"),
    SHANK("Shank", "stacking bleed", "0.7x damage, bleeding for 3 turns that stacks up to 3 times"),
    STEAL("Steal", "steals once per enemy", "0.8x damage, steals gold and maybe an item, once per enemy"),
    PARALYZING_DART("Paralyzing Dart", "may paralyze", "0.4x damage, 65% stun"),
    FLASH_BANG("Flash Bang", "blinds everyone", "0.3x damage to every enemy, their next attack misses"),
    SNEAKY_STAB("Sneaky Stab", "crits often, deadly from hiding", "1.0x damage, +20% crit, 1.5x from hiding"),
    FROM_THE_SHADOW("From the Shadow", "eats debuffs, executes",
            "1.0x damage +0.4x per debuff it eats, finishes foes under 20% HP (not bosses), leaps on a kill"),
    BUFF_PAWS("Buff Paws", PassiveEffect.STRENGTH, 1),
    THICC_FUR("Thicc Fur", PassiveEffect.ALL_DEFENSE, 2),
    EXTRA_CHONK("Extra Chonk", PassiveEffect.VITALITY, 2),
    SUCH_WEALTH("Such Wealth", PassiveEffect.GOLD_PERCENT, 10),
    CRITICAL_BORK("Critical Bork", PassiveEffect.CRIT_PERCENT, 5),
    BIG_BRAIN("Big Brain", PassiveEffect.EXPERIENCE_PERCENT, 5),
    GALAXY_BRAIN("Galaxy Brain", PassiveEffect.INTELLIGENCE, 1),
    COMFY_ROBE("Comfy Robe", PassiveEffect.MAGIC_DEFENSE, 2),
    QUICK_PAWS("Quick Paws", PassiveEffect.AGILITY, 1),
    LUCKY_TAIL("Lucky Tail", PassiveEffect.LUCK, 3),
    BIG_BONKER("Big Bonker", PassiveEffect.PHYSICAL_DAMAGE_PERCENT, 10),
    WEATHERPROOF_FUR("Weatherproof Fur", PassiveEffect.ALL_RESIST, 10),
    SHARP_CLAWS("Sharp Claws", PassiveEffect.PHYSICAL_DAMAGE_PERCENT, 10);

    public static final int DEFAULT_SKILL_RANKS = 3;
    public static final int MAGE_SKILL_RANKS = 2;

    private final String displayName;
    private final String hint;
    private final String detail;
    private final Passive passive;
    private final int maxRank;

    Talent(String displayName, String hint, String detail) {
        this(displayName, hint, detail, DEFAULT_SKILL_RANKS);
    }

    Talent(String displayName, String hint, String detail, int maxRank) {
        this.displayName = displayName;
        this.hint = hint;
        this.detail = detail;
        this.passive = null;
        this.maxRank = maxRank;
    }

    Talent(String displayName, PassiveEffect effect, int amount) {
        this.displayName = displayName;
        this.hint = null;
        this.detail = null;
        this.passive = new Passive(effect, amount);
        this.maxRank = 1;
    }

    public static Optional<Talent> forSkill(SkillType skill) {
        return Arrays.stream(values())
                .filter(talent -> talent.isActive() && talent.name().equals(skill.name()))
                .findFirst();
    }

    public String displayName() {
        return displayName;
    }

    public Optional<String> hint() {
        return Optional.ofNullable(hint);
    }

    public Optional<String> detail() {
        return Optional.ofNullable(detail);
    }

    public Optional<Passive> passive() {
        return Optional.ofNullable(passive);
    }

    public int maxRank() {
        return maxRank;
    }

    public boolean isActive() {
        return passive == null;
    }
}
