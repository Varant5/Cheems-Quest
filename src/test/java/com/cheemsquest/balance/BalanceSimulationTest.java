package com.cheemsquest.balance;

import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.ScalingProfile;
import com.cheemsquest.engine.attribute.StatBonus;
import com.cheemsquest.engine.combat.Battle;
import com.cheemsquest.engine.combat.BattleStatus;
import com.cheemsquest.engine.combat.PerEnemyAi;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.SkillType;
import com.cheemsquest.engine.skilltree.SkillTree;
import com.cheemsquest.engine.skilltree.Talent;
import com.cheemsquest.persistence.Enemy;
import com.cheemsquest.persistence.EnemyRepository;
import com.cheemsquest.persistence.ItemRepository;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class BalanceSimulationTest {

    private static final int FIGHTS = 2_000;
    private static final int MAX_ROUNDS = 100;
    private static final List<Talent> TALENT_PATH = List.of(
            Talent.BUFF_PAWS, Talent.BITE, Talent.EXTRA_CHONK, Talent.CRITICAL_BORK, Talent.THICC_FUR);
    private static final List<Attribute> POINT_PATTERN = List.of(Attribute.STRENGTH, Attribute.VITALITY);

    private static final List<String> STARTER = List.of("VERY_STICK");
    private static final List<String> BASEMENT_LOOT = List.of("VERY_STICK", "KARENS_WIG", "SOGGY_RAINCOAT",
            "SPIKY_COLLAR");
    private static final List<String> TOWER_LOOT = List.of("SPIKY_STICK", "STONKS_HELMET", "BUFF_HARNESS",
            "SPIKY_COLLAR");
    private static final List<String> MOUNTAIN_LOOT = List.of("SPIKY_STICK", "STONKS_HELMET", "BUFF_HARNESS",
            "BAT_FANG_NECKLACE");

    @Autowired
    private EnemyRepository enemies;

    @Autowired
    private ItemRepository items;

    record Scenario(String name, int level, List<String> gear, List<String> foes, int powerPercent,
                    double minWin, double maxWin) {

        Scenario(String name, int level, List<String> gear, List<String> foes, double minWin, double maxWin) {
            this(name, level, gear, foes, 100, minWin, maxWin);
        }
    }

    record Outcome(Scenario scenario, CombatStats player, double winRate, double rounds, double hpLeft) {
    }

    static List<Scenario> scenarios() {
        return List.of(
                new Scenario("Forest: Lil Doge", 1, STARTER, List.of("LIL_DOGE"), 0.97, 1.0),
                new Scenario("Basement: Karen", 1, STARTER, List.of("KAREN_DOGE"), 0.95, 1.0),
                new Scenario("Basement: Karen + Lil Doge", 1, STARTER, List.of("KAREN_DOGE", "LIL_DOGE"), 0.7, 0.97),
                new Scenario("Basement: 2 Karens", 2, STARTER, List.of("KAREN_DOGE", "KAREN_DOGE"), 0.6, 0.97),
                new Scenario("Basement: 3 Karens", 3, BASEMENT_LOOT, List.of("KAREN_DOGE", "KAREN_DOGE", "KAREN_DOGE"),
                        0.6, 1.0),
                new Scenario("Swamp: Soggy Shibe", 2, BASEMENT_LOOT, List.of("SOGGY_SHIBE"), 0.95, 1.0),
                new Scenario("Swamp: 2 Soggy Shibes", 2, BASEMENT_LOOT, List.of("SOGGY_SHIBE", "SOGGY_SHIBE"), 0.75, 1.0),
                new Scenario("Tower: Buff Doge", 3, BASEMENT_LOOT, List.of("BUFF_DOGE"), 0.4, 0.75),
                new Scenario("Pass: Mountain Goat", 4, TOWER_LOOT, List.of("MOUNTAIN_GOAT_DOGE"), 0.95, 1.0),
                new Scenario("Pass: 2 Mountain Goats", 4, TOWER_LOOT,
                        List.of("MOUNTAIN_GOAT_DOGE", "MOUNTAIN_GOAT_DOGE"), 0.45, 0.9),
                new Scenario("Cave: Cave Bat", 4, TOWER_LOOT, List.of("CAVE_BAT_SHIBE"), 0.95, 1.0),
                new Scenario("Cave: 2 Cave Bats", 4, TOWER_LOOT, List.of("CAVE_BAT_SHIBE", "CAVE_BAT_SHIBE"), 0.6, 0.95),
                new Scenario("Mines elite: Cave Bat +60%", 4, TOWER_LOOT, List.of("CAVE_BAT_SHIBE"), 160, 0.7, 0.97),
                new Scenario("Mines boss: Gold Digger", 5, MOUNTAIN_LOOT, List.of("GOLD_DIGGER_DOGE"), 0.5, 0.85),
                new Scenario("Peak boss: Snow Doge", 5, MOUNTAIN_LOOT, List.of("SNOW_DOGE"), 0.4, 0.75));
    }

    @Test
    void everyFightIsWinnableButNotFree() {
        List<Outcome> outcomes = scenarios().stream().map(this::simulate).toList();
        String report = report(outcomes);
        System.out.println(report);

        SoftAssertions softly = new SoftAssertions();
        for (Outcome outcome : outcomes) {
            softly.assertThat(outcome.winRate())
                    .as("%s win rate%n%s", outcome.scenario().name(), report)
                    .isBetween(outcome.scenario().minWin(), outcome.scenario().maxWin());
        }
        softly.assertAll();
    }

    Outcome simulate(Scenario scenario) {
        CombatStats playerStats = playerStats(scenario);
        Set<Talent> talents = talents(scenario.level());
        List<Enemy> foes = scenario.foes().stream().map(code -> enemies.findById(code).orElseThrow()).toList();
        Random rng = new Random(scenario.name().hashCode());
        int wins = 0;
        long rounds = 0;
        long hpLeft = 0;
        for (int fight = 0; fight < FIGHTS; fight++) {
            Combatant player = new Combatant("Cheems", playerStats);
            List<Combatant> combatants = new ArrayList<>();
            PerEnemyAi ai = new PerEnemyAi();
            for (int i = 0; i < foes.size(); i++) {
                Combatant foe = new Combatant(foes.get(i).getName() + " " + i,
                        foes.get(i).stats().scaled(scenario.powerPercent()));
                combatants.add(foe);
                ai.assign(foe, foes.get(i).ai());
            }
            Battle battle = new Battle(player, combatants, ai, rng);
            int round = 0;
            while (battle.getStatus() == BattleStatus.PLAYER_TURN && round < MAX_ROUNDS) {
                Combatant target = weakest(combatants);
                battle.act(chooseSkill(talents, player, target), target);
                round++;
            }
            if (battle.getStatus() == BattleStatus.VICTORY) {
                wins++;
                hpLeft += player.getHp() * 100L / playerStats.maxHp();
            }
            rounds += round;
        }
        return new Outcome(scenario, playerStats, wins / (double) FIGHTS, rounds / (double) FIGHTS,
                wins == 0 ? 0 : hpLeft / (double) wins);
    }

    private CombatStats playerStats(Scenario scenario) {
        ScalingProfile profile = ScalingProfile.WARRIOR;
        Attributes attributes = profile.startingAttributes();
        int points = 2 * (scenario.level() - 1);
        for (int i = 0; i < points; i++) {
            attributes = attributes.plus(POINT_PATTERN.get(i % POINT_PATTERN.size()), 1);
        }
        StatBonus bonus = SkillTree.WARRIOR.statBonus(talents(scenario.level()));
        for (String code : scenario.gear()) {
            bonus = bonus.plus(items.findById(code).orElseThrow().bonus());
        }
        return profile.combatStats(attributes.plus(bonus.attributes()), bonus.combat());
    }

    private static Set<Talent> talents(int level) {
        Set<Talent> learned = EnumSet.noneOf(Talent.class);
        learned.addAll(TALENT_PATH.subList(0, Math.min(level - 1, TALENT_PATH.size())));
        return learned;
    }

    private static Combatant weakest(List<Combatant> foes) {
        return foes.stream().filter(Combatant::isAlive)
                .min((a, b) -> Integer.compare(a.getHp(), b.getHp()))
                .orElseThrow();
    }

    private static Skill chooseSkill(Set<Talent> talents, Combatant player, Combatant target) {
        int biteDamage = (int) (player.getStats().physicalAttack() * 1.6) - target.getStats().physicalDefense();
        if (talents.contains(Talent.BITE) && target.getHp() <= biteDamage) {
            return SkillType.BITE.skill();
        }
        return SkillType.BONK.skill();
    }

    static String report(List<Outcome> outcomes) {
        StringBuilder table = new StringBuilder("\n| Scenario | Lvl | Cheems HP/ATK/DEF | Win | Target | Rounds | HP left |\n")
                .append("|---|---|---|---|---|---|---|\n");
        for (Outcome outcome : outcomes) {
            CombatStats p = outcome.player();
            table.append(String.format(Locale.ROOT, "| %s | %d | %d/%d/%d | %.0f%% | %.0f-%.0f%% | %.1f | %.0f%% |%n",
                    outcome.scenario().name(), outcome.scenario().level(), p.maxHp(), p.physicalAttack(),
                    p.physicalDefense(), outcome.winRate() * 100, outcome.scenario().minWin() * 100,
                    outcome.scenario().maxWin() * 100, outcome.rounds(), outcome.hpLeft()));
        }
        return table.toString();
    }
}
