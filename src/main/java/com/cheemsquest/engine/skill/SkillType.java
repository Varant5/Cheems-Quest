package com.cheemsquest.engine.skill;

public enum SkillType {
    BONK(new Bonk(), true),
    BITE(new Bite(), true),
    BONKING_SPIN(new BonkingSpin(), true),
    STUNNING_RESPECT(new StunningRespect(), true),
    STONKS(new Stonks(), true),
    TOXIC_DROOL(new ToxicDrool(), false),
    FROST_BREATH(new FrostBreath(), false),
    HEADBUTT(new Headbutt(), false),
    BORK_BOLT(new BorkBolt(), false),
    SUCH_FIREBALL(new SuchFireball(), false),
    MUCH_ZAP_STORM(new MuchZapStorm(), false),
    BRAIN_FREEZE(new BrainFreeze(), false),
    MANA_NAP(new ManaNap(), false),
    SNEAKY_NIBBLE(new SneakyNibble(), false),
    DOUBLE_NIBBLE(new DoubleNibble(), false),
    POISON_PAW(new PoisonPaw(), false),
    BACKSTAB(new Backstab(), false),
    SMOKE_BORK(new SmokeBork(), false);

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
