package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.attribute.StatBonus;
import com.cheemsquest.engine.progression.Progression;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.cheemsquest.engine.skilltree.Talent.BACKSTAB;
import static com.cheemsquest.engine.skilltree.Talent.BIG_BONKER;
import static com.cheemsquest.engine.skilltree.Talent.BIG_BRAIN;
import static com.cheemsquest.engine.skilltree.Talent.BITE;
import static com.cheemsquest.engine.skilltree.Talent.BONK;
import static com.cheemsquest.engine.skilltree.Talent.BONKING_SPIN;
import static com.cheemsquest.engine.skilltree.Talent.BREAKTHROUGH;
import static com.cheemsquest.engine.skilltree.Talent.BUFF_PAWS;
import static com.cheemsquest.engine.skilltree.Talent.CHAIN_LIGHTNING;
import static com.cheemsquest.engine.skilltree.Talent.CLAW_SWIPE;
import static com.cheemsquest.engine.skilltree.Talent.COMFY_ROBE;
import static com.cheemsquest.engine.skilltree.Talent.CRITICAL_BORK;
import static com.cheemsquest.engine.skilltree.Talent.DEMOLISHING_STRIKE;
import static com.cheemsquest.engine.skilltree.Talent.DOUBLE_TAP;
import static com.cheemsquest.engine.skilltree.Talent.EARTHQUAKE;
import static com.cheemsquest.engine.skilltree.Talent.EARTH_SPIKE;
import static com.cheemsquest.engine.skilltree.Talent.EXTRA_CHONK;
import static com.cheemsquest.engine.skilltree.Talent.FAST_ATTACK;
import static com.cheemsquest.engine.skilltree.Talent.FIRE_BREATH;
import static com.cheemsquest.engine.skilltree.Talent.FLAME_CIRCLE;
import static com.cheemsquest.engine.skilltree.Talent.FLASH_BANG;
import static com.cheemsquest.engine.skilltree.Talent.FROM_THE_SHADOW;
import static com.cheemsquest.engine.skilltree.Talent.GALAXY_BRAIN;
import static com.cheemsquest.engine.skilltree.Talent.IN_THE_SHADOW;
import static com.cheemsquest.engine.skilltree.Talent.LIGHTNING_SPEED;
import static com.cheemsquest.engine.skilltree.Talent.LUCKY_TAIL;
import static com.cheemsquest.engine.skilltree.Talent.MANA_NAP;
import static com.cheemsquest.engine.skilltree.Talent.PARALYZING_DART;
import static com.cheemsquest.engine.skilltree.Talent.QUICK_PAWS;
import static com.cheemsquest.engine.skilltree.Talent.RAGE;
import static com.cheemsquest.engine.skilltree.Talent.REFLECTING;
import static com.cheemsquest.engine.skilltree.Talent.SAND_STORM;
import static com.cheemsquest.engine.skilltree.Talent.SHANK;
import static com.cheemsquest.engine.skilltree.Talent.SHARP_CLAWS;
import static com.cheemsquest.engine.skilltree.Talent.SNEAKY_STAB;
import static com.cheemsquest.engine.skilltree.Talent.STAFF_HIT;
import static com.cheemsquest.engine.skilltree.Talent.STEAL;
import static com.cheemsquest.engine.skilltree.Talent.STONKS;
import static com.cheemsquest.engine.skilltree.Talent.STORM;
import static com.cheemsquest.engine.skilltree.Talent.STUNNING_RESPECT;
import static com.cheemsquest.engine.skilltree.Talent.SUCH_WEALTH;
import static com.cheemsquest.engine.skilltree.Talent.THICC_FUR;
import static com.cheemsquest.engine.skilltree.Talent.THUNDER_STRIKE;
import static com.cheemsquest.engine.skilltree.Talent.TOXIC_FLASK;
import static com.cheemsquest.engine.skilltree.Talent.WATER_SPLASH;
import static com.cheemsquest.engine.skilltree.Talent.WEATHERPROOF_FUR;

public final class SkillTree {

    public static final SkillTree WARRIOR = threeBranchLayout(BONK,
            BUFF_PAWS, EXTRA_CHONK, SUCH_WEALTH,
            BITE, THICC_FUR, STONKS,
            CRITICAL_BORK, BIG_BRAIN,
            BONKING_SPIN, STUNNING_RESPECT)
            .link(THICC_FUR, BREAKTHROUGH)
            .link(BREAKTHROUGH, RAGE).link(BONKING_SPIN, RAGE).link(STUNNING_RESPECT, RAGE)
            .link(BONKING_SPIN, BIG_BONKER).link(STUNNING_RESPECT, WEATHERPROOF_FUR)
            .link(BIG_BONKER, DEMOLISHING_STRIKE).link(RAGE, DEMOLISHING_STRIKE)
            .link(WEATHERPROOF_FUR, REFLECTING).link(RAGE, REFLECTING)
            .place(BREAKTHROUGH, 2, 3)
            .place(BIG_BONKER, 0, 5).place(RAGE, 2, 5).place(WEATHERPROOF_FUR, 4, 5)
            .place(DEMOLISHING_STRIKE, 1, 6).place(REFLECTING, 3, 6)
            .build();

    public static final SkillTree MAGE = rootedAt(STAFF_HIT)
            .link(STAFF_HIT, GALAXY_BRAIN).link(STAFF_HIT, EXTRA_CHONK).link(STAFF_HIT, SUCH_WEALTH)
            .link(GALAXY_BRAIN, FIRE_BREATH).link(GALAXY_BRAIN, WATER_SPLASH)
            .link(SUCH_WEALTH, EARTH_SPIKE).link(SUCH_WEALTH, THUNDER_STRIKE)
            .link(EXTRA_CHONK, COMFY_ROBE)
            .link(COMFY_ROBE, WATER_SPLASH).link(COMFY_ROBE, EARTH_SPIKE).link(COMFY_ROBE, MANA_NAP)
            .link(FIRE_BREATH, FLAME_CIRCLE).link(WATER_SPLASH, STORM)
            .link(EARTH_SPIKE, SAND_STORM).link(THUNDER_STRIKE, CHAIN_LIGHTNING)
            .link(FLAME_CIRCLE, CRITICAL_BORK).link(STORM, CRITICAL_BORK)
            .link(MANA_NAP, BIG_BRAIN)
            .link(SAND_STORM, EARTHQUAKE).link(CHAIN_LIGHTNING, LIGHTNING_SPEED)
            .place(STAFF_HIT, 2, 0)
            .place(GALAXY_BRAIN, 0, 1).place(EXTRA_CHONK, 2, 1).place(SUCH_WEALTH, 4, 1)
            .place(FIRE_BREATH, 0, 2).place(WATER_SPLASH, 1, 2).place(COMFY_ROBE, 2, 2)
            .place(EARTH_SPIKE, 3, 2).place(THUNDER_STRIKE, 4, 2)
            .place(FLAME_CIRCLE, 0, 3).place(STORM, 1, 3).place(MANA_NAP, 2, 3)
            .place(SAND_STORM, 3, 3).place(CHAIN_LIGHTNING, 4, 3)
            .place(CRITICAL_BORK, 1, 4).place(BIG_BRAIN, 2, 4)
            .place(EARTHQUAKE, 3, 4).place(LIGHTNING_SPEED, 4, 4)
            .build();

    public static final SkillTree ROGUE = rootedAt(CLAW_SWIPE)
            .link(CLAW_SWIPE, QUICK_PAWS).link(CLAW_SWIPE, EXTRA_CHONK).link(CLAW_SWIPE, SUCH_WEALTH)
            .link(QUICK_PAWS, DOUBLE_TAP).link(DOUBLE_TAP, FAST_ATTACK).link(FAST_ATTACK, CRITICAL_BORK)
            .link(CRITICAL_BORK, SHARP_CLAWS)
            .link(EXTRA_CHONK, IN_THE_SHADOW).link(IN_THE_SHADOW, SNEAKY_STAB).link(SNEAKY_STAB, BACKSTAB)
            .link(SUCH_WEALTH, TOXIC_FLASK).link(TOXIC_FLASK, SHANK).link(SHANK, STEAL).link(STEAL, LUCKY_TAIL)
            .link(FAST_ATTACK, SNEAKY_STAB).link(SNEAKY_STAB, SHANK)
            .link(CRITICAL_BORK, PARALYZING_DART).link(BACKSTAB, PARALYZING_DART)
            .link(BACKSTAB, FLASH_BANG).link(STEAL, FLASH_BANG)
            .link(PARALYZING_DART, FROM_THE_SHADOW).link(FLASH_BANG, FROM_THE_SHADOW)
            .place(CLAW_SWIPE, 2, 0)
            .place(QUICK_PAWS, 0, 1).place(EXTRA_CHONK, 2, 1).place(SUCH_WEALTH, 4, 1)
            .place(DOUBLE_TAP, 0, 2).place(IN_THE_SHADOW, 2, 2).place(TOXIC_FLASK, 4, 2)
            .place(FAST_ATTACK, 0, 3).place(SNEAKY_STAB, 2, 3).place(SHANK, 4, 3)
            .place(CRITICAL_BORK, 0, 4).place(BACKSTAB, 2, 4).place(STEAL, 4, 4)
            .place(SHARP_CLAWS, 0, 5).place(PARALYZING_DART, 1, 5).place(FLASH_BANG, 3, 5).place(LUCKY_TAIL, 4, 5)
            .place(FROM_THE_SHADOW, 2, 6)
            .build();

    private final Talent root;
    private final Map<Talent, Set<Talent>> neighbours;
    private final Map<Talent, TreeSpot> spots;

    private SkillTree(Talent root, Map<Talent, Set<Talent>> neighbours, Map<Talent, TreeSpot> spots) {
        this.root = root;
        this.neighbours = neighbours;
        this.spots = spots;
    }

    public static Builder rootedAt(Talent root) {
        return new Builder(root);
    }

    public static Builder threeBranchLayout(Talent root,
                                            Talent left, Talent middle, Talent right,
                                            Talent leftSecond, Talent middleSecond, Talent rightSecond,
                                            Talent leftThird, Talent rightThird,
                                            Talent bottomLeft, Talent bottomRight) {
        return rootedAt(root)
                .link(root, left).link(root, middle).link(root, right)
                .link(left, leftSecond).link(leftSecond, leftThird).link(leftThird, bottomLeft)
                .link(middle, middleSecond).link(middleSecond, bottomLeft).link(middleSecond, bottomRight)
                .link(right, rightSecond).link(rightSecond, rightThird).link(rightThird, bottomRight)
                .place(root, 2, 0)
                .place(left, 0, 1).place(middle, 2, 1).place(right, 4, 1)
                .place(leftSecond, 0, 2).place(middleSecond, 2, 2).place(rightSecond, 4, 2)
                .place(leftThird, 0, 3).place(rightThird, 4, 3)
                .place(bottomLeft, 1, 4).place(bottomRight, 3, 4);
    }

    public Talent root() {
        return root;
    }

    public Set<Talent> talents() {
        return Collections.unmodifiableSet(neighbours.keySet());
    }

    public boolean contains(Talent talent) {
        return neighbours.containsKey(talent);
    }

    public Set<Talent> neighbours(Talent talent) {
        requireInTree(talent);
        return Collections.unmodifiableSet(neighbours.get(talent));
    }

    public Optional<TreeSpot> spot(Talent talent) {
        requireInTree(talent);
        return Optional.ofNullable(spots.get(talent));
    }

    public Set<Talent> learnedWithRoot(Set<Talent> learned) {
        Set<Talent> result = EnumSet.of(root);
        learned.stream().filter(this::contains).forEach(result::add);
        return result;
    }

    public TalentState state(Talent talent, Set<Talent> learned) {
        requireInTree(talent);
        Set<Talent> owned = learnedWithRoot(learned);
        if (owned.contains(talent)) {
            return TalentState.LEARNED;
        }
        boolean reachable = neighbours.get(talent).stream().anyMatch(owned::contains);
        return reachable ? TalentState.AVAILABLE : TalentState.LOCKED;
    }

    public int spentPoints(Set<Talent> learned) {
        return learnedWithRoot(learned).size() - 1;
    }

    public int availablePoints(int level, Set<Talent> learned) {
        return Progression.skillPointsForLevel(level) - spentPoints(learned);
    }

    public boolean canLearn(Talent talent, int level, Set<Talent> learned) {
        return state(talent, learned) == TalentState.AVAILABLE && availablePoints(level, learned) > 0;
    }

    public int rank(Talent talent, Set<Talent> learned, Map<Talent, Integer> ranks) {
        if (state(talent, learned) != TalentState.LEARNED) {
            return 0;
        }
        return ranks.getOrDefault(talent, 1);
    }

    public int upgradePoints(Map<Talent, Integer> ranks) {
        return ranks.entrySet().stream()
                .filter(entry -> contains(entry.getKey()))
                .mapToInt(entry -> Math.max(0, entry.getValue() - 1))
                .sum();
    }

    public int spentPoints(Set<Talent> learned, Map<Talent, Integer> ranks) {
        return spentPoints(learned) + upgradePoints(ranks);
    }

    public int availablePoints(int level, Set<Talent> learned, Map<Talent, Integer> ranks) {
        return availablePoints(level, learned) - upgradePoints(ranks);
    }

    public boolean canLearn(Talent talent, int level, Set<Talent> learned, Map<Talent, Integer> ranks) {
        return state(talent, learned) == TalentState.AVAILABLE && availablePoints(level, learned, ranks) > 0;
    }

    public boolean canUpgrade(Talent talent, int level, Set<Talent> learned, Map<Talent, Integer> ranks) {
        int rank = rank(talent, learned, ranks);
        return rank > 0 && rank < talent.maxRank() && availablePoints(level, learned, ranks) > 0;
    }

    public StatBonus statBonus(Set<Talent> learned) {
        return learnedWithRoot(learned).stream()
                .flatMap(talent -> talent.passive().stream())
                .map(Passive::statBonus)
                .reduce(StatBonus.NONE, StatBonus::plus);
    }

    public int percentBonus(PassiveEffect effect, Set<Talent> learned) {
        return learnedWithRoot(learned).stream()
                .flatMap(talent -> talent.passive().stream())
                .filter(passive -> passive.effect() == effect)
                .mapToInt(Passive::amount)
                .sum();
    }

    private void requireInTree(Talent talent) {
        if (!contains(talent)) {
            throw new IllegalArgumentException(talent + " is not part of this skill tree");
        }
    }

    public static final class Builder {

        private final Talent root;
        private final Map<Talent, Set<Talent>> neighbours = new EnumMap<>(Talent.class);
        private final Map<Talent, TreeSpot> spots = new EnumMap<>(Talent.class);

        private Builder(Talent root) {
            if (root == null) {
                throw new IllegalArgumentException("root is required");
            }
            this.root = root;
            neighbours.put(root, EnumSet.noneOf(Talent.class));
        }

        public Builder link(Talent first, Talent second) {
            if (first == null || second == null) {
                throw new IllegalArgumentException("linked talents are required");
            }
            if (first == second) {
                throw new IllegalArgumentException(first + " cannot link to itself");
            }
            neighbours.computeIfAbsent(first, talent -> EnumSet.noneOf(Talent.class)).add(second);
            neighbours.computeIfAbsent(second, talent -> EnumSet.noneOf(Talent.class)).add(first);
            return this;
        }

        public Builder place(Talent talent, int column, int row) {
            if (talent == null) {
                throw new IllegalArgumentException("placed talent is required");
            }
            TreeSpot spot = new TreeSpot(column, row);
            if (spots.containsValue(spot) && !spot.equals(spots.get(talent))) {
                throw new IllegalArgumentException("spot " + spot + " is already taken");
            }
            spots.put(talent, spot);
            return this;
        }

        public SkillTree build() {
            Set<Talent> reached = EnumSet.of(root);
            Deque<Talent> queue = new ArrayDeque<>(reached);
            while (!queue.isEmpty()) {
                for (Talent next : neighbours.get(queue.poll())) {
                    if (reached.add(next)) {
                        queue.add(next);
                    }
                }
            }
            if (reached.size() != neighbours.size()) {
                Set<Talent> unreachable = EnumSet.copyOf(neighbours.keySet());
                unreachable.removeAll(reached);
                throw new IllegalArgumentException("talents not reachable from " + root + ": " + unreachable);
            }
            Map<Talent, Set<Talent>> copy = new EnumMap<>(Talent.class);
            neighbours.forEach((talent, links) -> copy.put(talent, EnumSet.copyOf(links)));
            if (!neighbours.keySet().containsAll(spots.keySet())) {
                throw new IllegalArgumentException("placed talents must be linked into the tree");
            }
            return new SkillTree(root, copy, new EnumMap<>(spots));
        }
    }
}
