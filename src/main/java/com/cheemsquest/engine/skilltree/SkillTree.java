package com.cheemsquest.engine.skilltree;

import com.cheemsquest.engine.attribute.CombatBonus;
import com.cheemsquest.engine.progression.Progression;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static com.cheemsquest.engine.skilltree.Talent.BIG_BRAIN;
import static com.cheemsquest.engine.skilltree.Talent.BITE;
import static com.cheemsquest.engine.skilltree.Talent.BONK;
import static com.cheemsquest.engine.skilltree.Talent.BONKING_SPIN;
import static com.cheemsquest.engine.skilltree.Talent.BUFF_PAWS;
import static com.cheemsquest.engine.skilltree.Talent.CRITICAL_BORK;
import static com.cheemsquest.engine.skilltree.Talent.EXTRA_CHONK;
import static com.cheemsquest.engine.skilltree.Talent.STONKS;
import static com.cheemsquest.engine.skilltree.Talent.STUNNING_RESPECT;
import static com.cheemsquest.engine.skilltree.Talent.SUCH_WEALTH;
import static com.cheemsquest.engine.skilltree.Talent.THICC_FUR;

public final class SkillTree {

    public static final SkillTree CHEEMS = rootedAt(BONK)
            .link(BONK, BUFF_PAWS)
            .link(BONK, EXTRA_CHONK)
            .link(BONK, SUCH_WEALTH)
            .link(BUFF_PAWS, BITE)
            .link(BITE, CRITICAL_BORK)
            .link(CRITICAL_BORK, BONKING_SPIN)
            .link(EXTRA_CHONK, THICC_FUR)
            .link(THICC_FUR, BONKING_SPIN)
            .link(THICC_FUR, STUNNING_RESPECT)
            .link(SUCH_WEALTH, STONKS)
            .link(STONKS, BIG_BRAIN)
            .link(BIG_BRAIN, STUNNING_RESPECT)
            .build();

    private final Talent root;
    private final Map<Talent, Set<Talent>> neighbours;

    private SkillTree(Talent root, Map<Talent, Set<Talent>> neighbours) {
        this.root = root;
        this.neighbours = neighbours;
    }

    public static Builder rootedAt(Talent root) {
        return new Builder(root);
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

    public CombatBonus combatBonus(Set<Talent> learned) {
        return learnedWithRoot(learned).stream()
                .flatMap(talent -> talent.passive().stream())
                .map(Passive::combatBonus)
                .reduce(CombatBonus.NONE, CombatBonus::plus);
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
            return new SkillTree(root, copy);
        }
    }
}
