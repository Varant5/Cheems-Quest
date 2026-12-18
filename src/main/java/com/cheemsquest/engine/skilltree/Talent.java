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
    BORK_BOLT("Bork Bolt", "magic, ignores armor", "1.0x magic damage", Talent.MAGE_SKILL_RANKS),
    SUCH_FIREBALL("Such Fireball", "big boom, may fizzle", "1.5x magic damage, 25% miss", Talent.MAGE_SKILL_RANKS),
    MUCH_ZAP_STORM("Much Zap Storm", "zaps everyone", "0.6x magic damage to every enemy", Talent.MAGE_SKILL_RANKS),
    BRAIN_FREEZE("Brain Freeze", "may freeze", "0.6x magic damage, 50% stun", Talent.MAGE_SKILL_RANKS),
    MANA_NAP("Mana Nap", "heals, refills mana",
            "Heals 25% of max HP and restores 40% mana, then too drowsy to nap next turn", 1),
    SNEAKY_NIBBLE("Sneaky Nibble", "crits often", "1.0x damage, +15% crit"),
    DOUBLE_NIBBLE("Double Nibble", "bites twice", "Two 0.65x bites"),
    POISON_PAW("Poison Paw", "poisons", "0.5x damage, poison for 3 turns"),
    BACKSTAB("Backstab", "hurts the weakened", "1.0x damage, 1.7x on a stunned, poisoned or bleeding enemy"),
    SMOKE_BORK("Smoke Bork", "may stun everyone", "0.5x damage to every enemy, 30% stun each"),
    SHANK("Shank", "stacking bleed", "0.7x damage, bleeding for 3 turns that stacks up to 3 times"),
    YOINK("Yoink", "steals once per enemy", "0.8x damage, steals gold and maybe an item, once per enemy"),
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
    WEATHERPROOF_FUR("Weatherproof Fur", PassiveEffect.ALL_RESIST, 10);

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
