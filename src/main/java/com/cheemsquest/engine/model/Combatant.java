package com.cheemsquest.engine.model;

import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.DoubleSupplier;
import java.util.random.RandomGenerator;

public class Combatant {

    private final String name;
    private final CombatStats stats;
    private final Map<StatusType, StatusEffect> statuses = new EnumMap<>(StatusType.class);
    private final Map<String, Integer> cooldowns = new HashMap<>();
    private int hp;
    private boolean lucky;
    private boolean boss;
    private String intent;
    private ResourcePool pool;
    private int resource;
    private Charge charge;
    private Map<String, Integer> ranks = Map.of();
    private final Map<DamageType, Integer> damageBonus = new EnumMap<>(DamageType.class);
    private final Map<Element, Integer> elementBonus = new EnumMap<>(Element.class);
    private final Map<Perk, Integer> perks = new EnumMap<>(Perk.class);

    public Combatant(String name, CombatStats stats) {
        this(name, stats, stats.maxHp());
    }

    public Combatant(String name, CombatStats stats, int hp) {
        this.name = Objects.requireNonNull(name, "name");
        this.stats = Objects.requireNonNull(stats, "stats");
        if (hp < 0 || hp > stats.maxHp()) {
            throw new IllegalArgumentException("hp must be in [0, " + stats.maxHp() + "], got " + hp);
        }
        this.hp = hp;
    }

    public int takeDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("damage cannot be negative, got " + amount);
        }
        int dealt = Math.min(amount, hp);
        hp -= dealt;
        return dealt;
    }

    public int heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("healing cannot be negative, got " + amount);
        }
        if (!isAlive()) {
            throw new IllegalStateException(name + " is down and cannot be healed");
        }
        int healed = Math.min(amount, stats.maxHp() - hp);
        hp += healed;
        return healed;
    }

    public Combatant fueledBy(ResourcePool pool, int current) {
        Objects.requireNonNull(pool, "pool");
        if (current < 0 || current > pool.max()) {
            throw new IllegalArgumentException(pool.type().displayName() + " must be in [0, " + pool.max()
                    + "], got " + current);
        }
        this.pool = pool;
        this.resource = current;
        return this;
    }

    public Combatant fueledBy(ResourcePool pool) {
        return fueledBy(pool, pool.max());
    }

    public Combatant withRanks(Map<String, Integer> ranks) {
        this.ranks = Map.copyOf(ranks);
        return this;
    }

    public int rankOf(String skill) {
        return ranks.getOrDefault(skill, 1);
    }

    public Combatant withDamageBonus(DamageType type, int percent) {
        if (percent < 0) {
            throw new IllegalArgumentException("damage bonus cannot be negative, got " + percent);
        }
        damageBonus.put(type, percent);
        return this;
    }

    public int damageBonus(DamageType type) {
        return damageBonus.getOrDefault(type, 0);
    }

    public Combatant withElementBonus(Element element, int percent) {
        if (percent < 0) {
            throw new IllegalArgumentException("element bonus cannot be negative, got " + percent);
        }
        elementBonus.put(element, percent);
        return this;
    }

    public int elementBonus(Element element) {
        return elementBonus.getOrDefault(element, 0);
    }

    public Combatant withPerk(Perk perk, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("perk amount cannot be negative, got " + amount);
        }
        perks.put(perk, amount);
        return this;
    }

    public int perk(Perk perk) {
        return perks.getOrDefault(perk, 0);
    }

    public boolean canAfford(int cost) {
        return pool == null || resource >= cost;
    }

    public void spend(int cost) {
        if (cost < 0) {
            throw new IllegalArgumentException("cost cannot be negative, got " + cost);
        }
        if (!canAfford(cost)) {
            throw new IllegalStateException(name + " needs " + cost + " " + pool.type().displayName()
                    + " but has " + resource);
        }
        if (pool != null) {
            resource -= cost;
        }
    }

    public int restore(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("restored amount cannot be negative, got " + amount);
        }
        if (pool == null) {
            return 0;
        }
        int restored = Math.min(amount, pool.max() - resource);
        resource += restored;
        return restored;
    }

    public int regenerate() {
        return pool == null ? 0 : restore(pool.regenPerTurn());
    }

    public Optional<ResourcePool> getPool() {
        return Optional.ofNullable(pool);
    }

    public int getResource() {
        return resource;
    }

    public Optional<Charge> getCharge() {
        return Optional.ofNullable(charge);
    }

    public boolean isCharging(String skill) {
        return charge != null && charge.skill().equals(skill);
    }

    public void holdCharge(Charge charge) {
        this.charge = Objects.requireNonNull(charge, "charge");
    }

    public void absorbIntoCharge(int damage) {
        if (charge != null && damage > 0) {
            charge = charge.absorb(damage);
        }
    }

    public Optional<Charge> dropCharge() {
        Optional<Charge> dropped = Optional.ofNullable(charge);
        charge = null;
        return dropped;
    }

    public void afflict(StatusEffect effect) {
        Objects.requireNonNull(effect, "effect");
        statuses.merge(effect.type(), effect, StatusEffect::merge);
    }

    public void cure(StatusType type) {
        statuses.remove(type);
    }

    public void consumeOne(StatusType type) {
        StatusEffect effect = statuses.get(type);
        if (effect == null) {
            return;
        }
        if (effect.power() <= 1) {
            statuses.remove(type);
        } else {
            statuses.put(type, new StatusEffect(type, effect.turns(), effect.power() - 1));
        }
    }

    public void startCooldown(String skill, int turns) {
        if (turns <= 0) {
            throw new IllegalArgumentException("cooldown must last at least one turn, got " + turns);
        }
        cooldowns.put(skill, turns + 1);
    }

    public void restoreCooldown(String skill, int remaining) {
        if (remaining > 0) {
            cooldowns.put(skill, remaining);
        }
    }

    public boolean isReady(String skill) {
        return !cooldowns.containsKey(skill);
    }

    public boolean isReadyNextTurn(String skill) {
        return cooldowns.getOrDefault(skill, 0) <= 1;
    }

    public Optional<String> getIntent() {
        return Optional.ofNullable(intent);
    }

    public void planIntent(String skill) {
        this.intent = skill;
    }

    public Map<String, Integer> getCooldowns() {
        return Map.copyOf(cooldowns);
    }

    public List<StatusEffect> getStatuses() {
        return List.copyOf(statuses.values());
    }

    public boolean has(StatusType type) {
        return statuses.containsKey(type);
    }

    public boolean keeps(StatusType type) {
        StatusEffect effect = statuses.get(type);
        return effect != null && (!type.wearsOff() || effect.turns() > 1);
    }

    public Optional<StatusEffect> status(StatusType type) {
        return Optional.ofNullable(statuses.get(type));
    }

    public List<StatusType> debuffs() {
        return statuses.keySet().stream().filter(StatusType::isDebuff).toList();
    }

    public Combatant asBoss() {
        this.boss = true;
        return this;
    }

    public boolean isBoss() {
        return boss;
    }

    public int power(StatusType type) {
        StatusEffect effect = statuses.get(type);
        return effect == null ? 0 : effect.power();
    }

    public List<StatusTick> startTurn() {
        return tick(() -> 1.0);
    }

    public List<StatusTick> startTurn(RandomGenerator rng) {
        return tick(rng::nextDouble);
    }

    private List<StatusTick> tick(DoubleSupplier roll) {
        List<StatusTick> ticks = new ArrayList<>();
        StatusEffect poison = statuses.get(StatusType.POISON);
        if (poison != null && isAlive()) {
            ticks.add(new StatusTick(this, StatusType.POISON, takeDamage(poison.power())));
        }
        StatusEffect bleed = statuses.get(StatusType.BLEED);
        if (bleed != null && isAlive()) {
            ticks.add(new StatusTick(this, StatusType.BLEED, takeDamage(bleed.power())));
        }
        StatusEffect burn = statuses.get(StatusType.BURN);
        if (burn != null && isAlive()) {
            ticks.add(new StatusTick(this, StatusType.BURN, takeDamage(burn.power())));
        }
        if (statuses.containsKey(StatusType.STUN) && isAlive()) {
            ticks.add(new StatusTick(this, StatusType.STUN, 0));
        } else if (statuses.containsKey(StatusType.SHOCKED) && isAlive()
                && roll.getAsDouble() < power(StatusType.SHOCKED) / 100.0) {
            ticks.add(new StatusTick(this, StatusType.SHOCKED, 0));
        }
        Iterator<Map.Entry<StatusType, StatusEffect>> entries = statuses.entrySet().iterator();
        while (entries.hasNext()) {
            Map.Entry<StatusType, StatusEffect> entry = entries.next();
            StatusEffect effect = entry.getValue();
            if (!effect.type().wearsOff()) {
                continue;
            }
            if (effect.turns() == 1) {
                entries.remove();
            } else {
                entry.setValue(new StatusEffect(effect.type(), effect.turns() - 1, effect.power()));
            }
        }
        cooldowns.replaceAll((skill, remaining) -> remaining - 1);
        cooldowns.values().removeIf(remaining -> remaining <= 0);
        return ticks;
    }

    public void bless() {
        lucky = true;
    }

    public boolean isLucky() {
        return lucky;
    }

    public boolean consumeLuck() {
        boolean wasLucky = lucky;
        lucky = false;
        return wasLucky;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public String getName() {
        return name;
    }

    public CombatStats getStats() {
        return stats;
    }

    public int getHp() {
        return hp;
    }

    @Override
    public String toString() {
        return name + " (" + hp + "/" + stats.maxHp() + " HP)";
    }
}
