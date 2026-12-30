package com.cheemsquest.engine.skill;

import java.util.Arrays;
import java.util.Optional;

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
    STAFF_HIT(new StaffHit(), true),
    FIRE_BREATH(new FireBreath(), true),
    FLAME_CIRCLE(new FlameCircle(), true),
    WATER_SPLASH(new WaterSplash(), true),
    STORM(new Storm(), true),
    EARTH_SPIKE(new EarthSpike(), true),
    SAND_STORM(new SandStorm(), true),
    EARTHQUAKE(new Earthquake(), true),
    THUNDER_STRIKE(new ThunderStrike(), true),
    CHAIN_LIGHTNING(new ChainLightning(), true),
    LIGHTNING_SPEED(new LightningSpeed(), true),
    MANA_NAP(new ManaNap(), true),
    BORK_BOLT(new BorkBolt(), false),
    SUCH_FIREBALL(new SuchFireball(), false),
    MUCH_ZAP_STORM(new MuchZapStorm(), false),
    BRAIN_FREEZE(new BrainFreeze(), false),
    CLAW_SWIPE(new ClawSwipe(), true),
    DOUBLE_TAP(new DoubleTap(), true),
    FAST_ATTACK(new FastAttack(), true),
    IN_THE_SHADOW(new InTheShadow(), true),
    BACKSTAB(new Backstab(), true),
    TOXIC_FLASK(new ToxicFlask(), true),
    SHANK(new Shank(), true),
    STEAL(new Steal(), true),
    PARALYZING_DART(new ParalyzingDart(), true),
    FLASH_BANG(new FlashBang(), true),
    SNEAKY_STAB(new SneakyStab(), true),
    FROM_THE_SHADOW(new FromTheShadow(), true),
    SNEAKY_NIBBLE(new SneakyNibble(), false),
    DOUBLE_NIBBLE(new DoubleNibble(), false),
    QUICK_STEPS(new QuickSteps(), false),
    FLASHING_LIGHT(new FlashingLight(), false),
    FAME(new Fame(), false),
    CARNET_TOSS(new CarnetToss(), false),
    HAMMERFIST(new Hammerfist(), false),
    FLEX(new Flex(), false),
    PROTEIN_SHAKE(new ProteinShake(), false),
    LEG_DAY_STOMP(new LegDayStomp(), false),
    RAISE_DEAD(new RaiseDead(), false),
    BONE_BONK(new BoneBonk(), false),
    WRIST_TOSS(new WristToss(), false);

    private final Skill skill;
    private final boolean playerSkill;

    SkillType(Skill skill, boolean playerSkill) {
        this.skill = skill;
        this.playerSkill = playerSkill;
    }

    public static Optional<SkillType> find(String code) {
        return Arrays.stream(values()).filter(type -> type.name().equals(code)).findFirst();
    }

    public Skill skill() {
        return skill;
    }

    public boolean isPlayerSkill() {
        return playerSkill;
    }
}
