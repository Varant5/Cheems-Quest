package com.cheemsquest.engine.skill;

public enum SkillType {
    BONK(new Bonk(), true),
    BITE(new Bite(), true),
    BONKING_SPIN(new BonkingSpin(), true),
    STUNNING_RESPECT(new StunningRespect(), true),
    STONKS(new Stonks(), true),
    BREAKTHROUGH(new Breakthrough(), true),
    RAGE(new Rage(), true),
    DEMOLISHING_STRIKE(new DemolishingStrike(), true),
    REFLECTING(new Reflecting(), true),
    TOXIC_DROOL(new ToxicDrool(), false),
    FROST_BREATH(new FrostBreath(), false),
    HEADBUTT(new Headbutt(), false),
    BORK_BOLT(new BorkBolt(), true),
    SUCH_FIREBALL(new SuchFireball(), true),
    MUCH_ZAP_STORM(new MuchZapStorm(), true),
    BRAIN_FREEZE(new BrainFreeze(), true),
    MANA_NAP(new ManaNap(), true),
    SNEAKY_NIBBLE(new SneakyNibble(), true),
    DOUBLE_NIBBLE(new DoubleNibble(), true),
    POISON_PAW(new PoisonPaw(), true),
    BACKSTAB(new Backstab(), true),
    SMOKE_BORK(new SmokeBork(), true),
    SHANK(new Shank(), true),
    YOINK(new Yoink(), true),
    QUICK_STEPS(new QuickSteps(), false),
    FLASHING_LIGHT(new FlashingLight(), false),
    FAME(new Fame(), false),
    CARNET_TOSS(new CarnetToss(), false),
    HAMMERFIST(new Hammerfist(), false),
    FLEX(new Flex(), false),
    PROTEIN_SHAKE(new ProteinShake(), false),
    LEG_DAY_STOMP(new LegDayStomp(), false);

    private final Skill skill;
    private final boolean playerSkill;

    SkillType(Skill skill, boolean playerSkill) {
        this.skill = skill;
        this.playerSkill = playerSkill;
    }

    public Skill skill() {
        return skill;
    }

    public boolean isPlayerSkill() {
        return playerSkill;
    }
}
