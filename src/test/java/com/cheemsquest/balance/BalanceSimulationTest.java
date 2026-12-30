package com.cheemsquest.balance;

import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.attribute.Resistances;
import com.cheemsquest.engine.attribute.ScalingProfile;
import com.cheemsquest.engine.attribute.StatBonus;
import com.cheemsquest.engine.combat.Battle;
import com.cheemsquest.engine.combat.BattleStatus;
import com.cheemsquest.engine.combat.PerEnemyAi;
import com.cheemsquest.engine.combat.Summoner;
import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.item.EquipmentSlot;
import com.cheemsquest.engine.item.Loadout;
import com.cheemsquest.engine.item.OffHandKind;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.Perk;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.skill.SkillType;
import com.cheemsquest.engine.skilltree.Passive;
import com.cheemsquest.engine.skilltree.PassiveEffect;
import com.cheemsquest.engine.skilltree.SkillTree;
import com.cheemsquest.engine.skilltree.Talent;
import com.cheemsquest.persistence.Enemy;
import com.cheemsquest.persistence.EnemyRepository;
import com.cheemsquest.persistence.Item;
import com.cheemsquest.persistence.ItemRepository;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class BalanceSimulationTest {

    private static final int FIGHTS = 2_000;
    private static final int MAX_ROUNDS = 100;
    private static final double PLAYSTYLE_SLACK = 0.2;
    private static final double PLAYSTYLE_FLOOR_SLACK = 0.05;

    enum Stage {
        STARTER, BASEMENT, TOWER, MOUNTAIN, LIBRARY, ENDGAME
    }

    @FunctionalInterface
    interface Tactics {
        SkillType choose(Set<Talent> known, Combatant player, Combatant target, int livingFoes);
    }

    record Build(CharacterClass characterClass, List<Attribute> pointPattern, List<Talent> talentPath,
                 Map<Stage, List<String>> gear, Tactics tactics) {
    }

    record Scenario(String name, int level, Stage stage, List<String> foes, int powerPercent,
                    double minWin, double maxWin) {

        Scenario(String name, int level, Stage stage, List<String> foes, double minWin, double maxWin) {
            this(name, level, stage, foes, 100, minWin, maxWin);
        }
    }

    record Outcome(Scenario scenario, Build build, CombatStats player, double winRate, double hpLeft) {
    }

    @Autowired
    private EnemyRepository enemies;

    @Autowired
    private ItemRepository items;

    static List<Scenario> scenarios() {
        return List.of(
                new Scenario("Forest: Lil Doge", 1, Stage.STARTER, List.of("LIL_DOGE"), 0.97, 1.0),
                new Scenario("Basement: Karen", 1, Stage.STARTER, List.of("KAREN_DOGE"), 0.95, 1.0),
                new Scenario("Basement: Karen + Lil Doge", 1, Stage.STARTER, List.of("KAREN_DOGE", "LIL_DOGE"),
                        0.7, 0.97),
                new Scenario("Basement: 2 Karens", 2, Stage.STARTER, List.of("KAREN_DOGE", "KAREN_DOGE"), 0.6, 0.97),
                new Scenario("Basement: 3 Karens", 3, Stage.BASEMENT,
                        List.of("KAREN_DOGE", "KAREN_DOGE", "KAREN_DOGE"), 0.6, 1.0),
                new Scenario("Swamp: Soggy Shibe", 2, Stage.BASEMENT, List.of("SOGGY_SHIBE"), 0.95, 1.0),
                new Scenario("Swamp: 2 Soggy Shibes", 2, Stage.BASEMENT, List.of("SOGGY_SHIBE", "SOGGY_SHIBE"),
                        0.75, 1.0),
                new Scenario("Basement boss: Buff Doge", 4, Stage.BASEMENT, List.of("BUFF_DOGE"), 0.4, 0.75),
                new Scenario("Pass: Mountain Goat", 4, Stage.TOWER, List.of("MOUNTAIN_GOAT_DOGE"), 0.95, 1.0),
                new Scenario("Pass: 2 Mountain Goats", 4, Stage.TOWER,
                        List.of("MOUNTAIN_GOAT_DOGE", "MOUNTAIN_GOAT_DOGE"), 0.45, 0.9),
                new Scenario("Cave: Cave Bat", 4, Stage.TOWER, List.of("CAVE_BAT_SHIBE"), 0.95, 1.0),
                new Scenario("Cave: 2 Cave Bats", 4, Stage.TOWER, List.of("CAVE_BAT_SHIBE", "CAVE_BAT_SHIBE"),
                        0.6, 0.97),
                new Scenario("Mines elite: Cave Bat +90%", 4, Stage.TOWER, List.of("CAVE_BAT_SHIBE"), 190, 0.7, 0.97),
                new Scenario("Fitness: Fitness Doge", 5, Stage.TOWER, List.of("FITNESS_DOGE"), 0.95, 1.0),
                new Scenario("Fitness: Influencer Doge", 5, Stage.TOWER, List.of("INFLUENCER_DOGE"), 0.95, 1.0),
                new Scenario("Fitness: Fitness + Influencer", 5, Stage.TOWER,
                        List.of("FITNESS_DOGE", "INFLUENCER_DOGE"), 0.7, 0.97),
                new Scenario("Fitness: 2 Fitness Doges", 5, Stage.TOWER, List.of("FITNESS_DOGE", "FITNESS_DOGE"),
                        0.7, 0.97),
                new Scenario("Fitness: 3 Influencers + fan", 5, Stage.TOWER,
                        List.of("INFLUENCER_DOGE", "INFLUENCER_DOGE", "INFLUENCER_DOGE"), 0.0, 0.75),
                new Scenario("Weight room: Upperpart Doge", 6, Stage.TOWER, List.of("UPPERPART_DOGE"), 0.85, 1.0),
                new Scenario("Weight room: 2 Influencers", 6, Stage.TOWER,
                        List.of("INFLUENCER_DOGE", "INFLUENCER_DOGE"), 0.8, 1.0),
                new Scenario("Mines boss: Gold Digger", 5, Stage.MOUNTAIN, List.of("GOLD_DIGGER_DOGE"), 0.5, 0.85),
                new Scenario("Peak boss: Snow Doge", 5, Stage.MOUNTAIN, List.of("SNOW_DOGE"), 0.4, 0.75),
                new Scenario("Glade: Mushroom Shibe", 6, Stage.MOUNTAIN, List.of("MUSHROOM_SHIBE"), 0.95, 1.0),
                new Scenario("Glade: Pixie Doge", 6, Stage.MOUNTAIN, List.of("PIXIE_DOGE"), 0.95, 1.0),
                new Scenario("Glade: Mushroom + Pixie", 6, Stage.MOUNTAIN,
                        List.of("MUSHROOM_SHIBE", "PIXIE_DOGE"), 0.55, 0.95),
                new Scenario("Hall: Haunted Book", 7, Stage.MOUNTAIN, List.of("HAUNTED_BOOK_DOGE"), 0.95, 1.0),
                new Scenario("Stacks: Shushing Librarian", 7, Stage.MOUNTAIN, List.of("SHUSHING_LIBRARIAN"),
                        0.95, 1.0),
                new Scenario("Stacks: Book + Librarian", 7, Stage.MOUNTAIN,
                        List.of("HAUNTED_BOOK_DOGE", "SHUSHING_LIBRARIAN"), 0.55, 1.0),
                new Scenario("Reading: Corgi Mage", 7, Stage.MOUNTAIN, List.of("APPRENTICE_CORGI_MAGE"), 0.95, 1.0),
                new Scenario("Reading: Arcane Gargoyle", 7, Stage.MOUNTAIN, List.of("ARCANE_GARGOYLE"), 0.75, 1.0),
                new Scenario("Stacks (library gear): Book + Librarian", 8, Stage.LIBRARY,
                        List.of("HAUNTED_BOOK_DOGE", "SHUSHING_LIBRARIAN"), 0.6, 1.0),
                new Scenario("Section: Librarian + Corgi Mage", 8, Stage.LIBRARY,
                        List.of("SHUSHING_LIBRARIAN", "APPRENTICE_CORGI_MAGE"), 0.55, 1.0),
                new Scenario("Section (library gear): Arcane Gargoyle", 8, Stage.LIBRARY, List.of("ARCANE_GARGOYLE"),
                        0.85, 1.0),
                new Scenario("Reading boss: Head Librarian", 8, Stage.LIBRARY, List.of("HEAD_LIBRARIAN"), 0.4, 0.75),
                new Scenario("Archive: Book + Corgi Mage +10%", 8, Stage.LIBRARY,
                        List.of("HAUNTED_BOOK_DOGE", "APPRENTICE_CORGI_MAGE"), 110, 0.45, 1.0),
                new Scenario("Archive: 3 Haunted Books +10%", 8, Stage.LIBRARY,
                        List.of("HAUNTED_BOOK_DOGE", "HAUNTED_BOOK_DOGE", "HAUNTED_BOOK_DOGE"), 110, 0.35, 1.0),
                new Scenario("Archive deep: Book + Corgi Mage +40%", 9, Stage.LIBRARY,
                        List.of("HAUNTED_BOOK_DOGE", "APPRENTICE_CORGI_MAGE"), 140, 0.4, 0.99),
                new Scenario("Archive elite: Corgi Mage +90%", 8, Stage.LIBRARY, List.of("APPRENTICE_CORGI_MAGE"), 190,
                        0.6, 0.97),
                new Scenario("Archive boss: Lich Doge", 9, Stage.LIBRARY, List.of("LICH_DOGE"), 0.5, 0.85),
                new Scenario("Vault boss: Banker Doge", 9, Stage.LIBRARY, List.of("BANKER_DOGE"), 0.5, 0.85),
                new Scenario("Vault: Town Watch + Pickpocket +30%", 9, Stage.LIBRARY,
                        List.of("TOWN_WATCH_DOGE", "PICKPOCKET_SHIBE"), 130, 0.5, 1.0),
                new Scenario("Alley: Pickpocket Shibe", 8, Stage.LIBRARY, List.of("PICKPOCKET_SHIBE"), 0.95, 1.0),
                new Scenario("Alley: Town Watch Doge", 8, Stage.LIBRARY, List.of("TOWN_WATCH_DOGE"), 0.95, 1.0),
                new Scenario("Alley: Pickpocket + Town Watch", 8, Stage.LIBRARY,
                        List.of("PICKPOCKET_SHIBE", "TOWN_WATCH_DOGE"), 0.6, 1.0),
                new Scenario("Alley: 3 Pickpockets", 9, Stage.LIBRARY,
                        List.of("PICKPOCKET_SHIBE", "PICKPOCKET_SHIBE", "PICKPOCKET_SHIBE"), 0.4, 1.0),
                new Scenario("Endgame: Head Librarian", 10, Stage.ENDGAME, List.of("HEAD_LIBRARIAN"), 0.9, 1.0),
                new Scenario("Endgame: Lich Doge", 10, Stage.ENDGAME, List.of("LICH_DOGE"), 0.9, 1.0),
                new Scenario("Endgame: Banker Doge", 10, Stage.ENDGAME, List.of("BANKER_DOGE"), 0.9, 1.0),
                new Scenario("Endgame: Archive elite Corgi Mage +90%", 10, Stage.ENDGAME,
                        List.of("APPRENTICE_CORGI_MAGE"), 190, 0.8, 1.0),
                new Scenario("Endgame: 3 Haunted Books +40%", 10, Stage.ENDGAME,
                        List.of("HAUNTED_BOOK_DOGE", "HAUNTED_BOOK_DOGE", "HAUNTED_BOOK_DOGE"), 140, 0.6, 1.0),
                new Scenario("Endgame: Town Watch + Pickpocket +60%", 10, Stage.ENDGAME,
                        List.of("TOWN_WATCH_DOGE", "PICKPOCKET_SHIBE"), 160, 0.8, 1.0));
    }

    static List<Build> builds() {
        return List.of(
                new Build(CharacterClass.WARRIOR,
                        List.of(Attribute.STRENGTH, Attribute.VITALITY),
                        List.of(Talent.BUFF_PAWS, Talent.BITE, Talent.EXTRA_CHONK, Talent.CRITICAL_BORK,
                                Talent.THICC_FUR, Talent.BONKING_SPIN, Talent.STUNNING_RESPECT, Talent.SUCH_WEALTH),
                        gear(List.of("VERY_STICK"),
                                List.of("VERY_STICK", "KARENS_WIG", "SOGGY_RAINCOAT", "SPIKY_COLLAR", "POT_LID",
                                        "GARDENING_GLOVES", "FLUFFY_SLIPPERS", "PLASTIC_RING"),
                                List.of("SPIKY_STICK", "STONKS_HELMET", "BUFF_HARNESS", "SPIKY_COLLAR", "POT_LID",
                                        "BOXING_GLOVES", "CLIMBING_BOOTS", "PLASTIC_RING"),
                                List.of("SPIKY_STICK", "STONKS_HELMET", "BUFF_HARNESS", "BAT_FANG_NECKLACE",
                                        "DOGHOUSE_DOOR", "BOXING_GLOVES", "CLIMBING_BOOTS", "GYM_MEMBERSHIP_RING"),
                                List.of("ENCYCLOPEDIA_BONK", "STONKS_HELMET", "BUFF_HARNESS", "MANA_CRYSTAL_AMULET",
                                        "DOGHOUSE_DOOR", "PROSPECTOR_GAUNTLETS", "GUARD_BOOTS",
                                        "GYM_MEMBERSHIP_RING"),
                                List.of("LEGENDARY_BONK", "SNOW_CROWN", "BUFF_HARNESS", "SUCH_WOW_NECKLACE",
                                        "PROSPECTOR_GAUNTLETS", "GUARD_BOOTS", "GYM_MEMBERSHIP_RING")),
                        BalanceSimulationTest::warriorTactics),
                new Build(CharacterClass.MAGE,
                        List.of(Attribute.INTELLIGENCE, Attribute.VITALITY),
                        List.of(Talent.GALAXY_BRAIN, Talent.FIRE_BREATH, Talent.EXTRA_CHONK, Talent.SUCH_WEALTH,
                                Talent.COMFY_ROBE, Talent.MANA_NAP, Talent.FLAME_CIRCLE, Talent.THUNDER_STRIKE),
                        gear(List.of("APPRENTICE_WAND"),
                                List.of("STAR_WAND", "TINFOIL_HAT", "SOGGY_RAINCOAT", "SPIKY_COLLAR", "MATCHBOX_TOME",
                                        "GARDENING_GLOVES", "RUBBER_BOOTS", "PLASTIC_RING"),
                                List.of("STAR_WAND", "STONKS_HELMET", "BUFF_HARNESS", "SPIKY_COLLAR", "MATCHBOX_TOME",
                                        "GARDENING_GLOVES", "CLIMBING_BOOTS", "RING_LIGHT"),
                                List.of("STAR_WAND", "STONKS_HELMET", "COMFY_WIZARD_ROBE", "SPIKY_COLLAR", "BEDTIME_STORYBOOK",
                                        "GARDENING_GLOVES", "CLIMBING_BOOTS", "RING_LIGHT"),
                                List.of("OWL_FEATHER_QUILL", "WIZARD_HAT", "STARRY_ROBE", "MANA_CRYSTAL_AMULET",
                                        "BATTERY_ORB", "GARDENING_GLOVES", "SLIPPERS_OF_SILENCE", "EMBER_RING"),
                                List.of("MUCH_WOW_GRIMOIRE", "SNOW_CROWN", "STARRY_ROBE", "MANA_CRYSTAL_AMULET",
                                        "SQUEAKY_ORB", "GARDENING_GLOVES", "SLIPPERS_OF_SILENCE", "RING_OF_FOUR_ELEMENTS")),
                        BalanceSimulationTest::mageTactics),
                new Build(CharacterClass.ROGUE,
                        List.of(Attribute.AGILITY, Attribute.VITALITY),
                        List.of(Talent.EXTRA_CHONK, Talent.SUCH_WEALTH, Talent.TOXIC_FLASK, Talent.IN_THE_SHADOW,
                                Talent.SNEAKY_STAB, Talent.BACKSTAB, Talent.SHANK, Talent.FLASH_BANG),
                        gear(List.of("RUSTY_DAGGER"),
                                List.of("SNEAKY_DAGGER", "KARENS_WIG", "COMFY_HOODIE", "SPIKY_COLLAR", "BUTTER_KNIFE",
                                        "GARDENING_GLOVES", "FLUFFY_SLIPPERS", "PLASTIC_RING"),
                                List.of("SNEAKY_DAGGER", "STONKS_HELMET", "BUFF_HARNESS", "SPIKY_COLLAR", "BUTTER_KNIFE",
                                        "BAT_WING_GLOVES", "RUNNING_SHOES", "PLASTIC_RING"),
                                List.of("SNEAKY_DAGGER", "STONKS_HELMET", "SHADOW_CLOAK", "BAT_FANG_NECKLACE",
                                        "SLEEVE_SHIV", "BAT_WING_GLOVES", "RUNNING_SHOES", "GYM_MEMBERSHIP_RING"),
                                List.of("BOOKMARK_SHIV", "BANDIT_MASK", "SHADOW_CLOAK", "MANA_CRYSTAL_AMULET",
                                        "SLEEVE_SHIV", "PICKPOCKET_GLOVES", "SNOW_STALKER_BOOTS",
                                        "GYM_MEMBERSHIP_RING"),
                                List.of("MUCH_SNEAK_STILETTO", "SNOW_CROWN", "SHADOW_CLOAK", "SUCH_WOW_NECKLACE",
                                        "SLEEVE_SHIV", "PICKPOCKET_GLOVES", "SNOW_STALKER_BOOTS", "GYM_MEMBERSHIP_RING")),
                        BalanceSimulationTest::rogueTactics));
    }

    static Build breakerWarrior() {
        Build warrior = builds().getFirst();
        return new Build(warrior.characterClass(), warrior.pointPattern(),
                List.of(Talent.EXTRA_CHONK, Talent.THICC_FUR, Talent.BREAKTHROUGH, Talent.BUFF_PAWS, Talent.BITE,
                        Talent.RAGE, Talent.BONKING_SPIN, Talent.CRITICAL_BORK),
                warrior.gear(), BalanceSimulationTest::breakerTactics);
    }

    static Build rankedWarrior() {
        Build warrior = builds().getFirst();
        return new Build(warrior.characterClass(), warrior.pointPattern(),
                List.of(Talent.BUFF_PAWS, Talent.BONK, Talent.BITE, Talent.BONK, Talent.EXTRA_CHONK,
                        Talent.CRITICAL_BORK, Talent.THICC_FUR, Talent.BONKING_SPIN),
                warrior.gear(), warrior.tactics());
    }

    static Build stormMage() {
        Build mage = builds().get(1);
        return new Build(mage.characterClass(), mage.pointPattern(),
                List.of(Talent.GALAXY_BRAIN, Talent.SUCH_WEALTH, Talent.THUNDER_STRIKE, Talent.WATER_SPLASH,
                        Talent.EXTRA_CHONK, Talent.COMFY_ROBE, Talent.STORM, Talent.CHAIN_LIGHTNING),
                stormGear(mage.gear()), BalanceSimulationTest::stormTactics);
    }

    private static Map<Stage, List<String>> stormGear(Map<Stage, List<String>> fireGear) {
        Map<String, String> swaps = Map.of("MATCHBOX_TOME", "BATTERY_ORB", "BEDTIME_STORYBOOK", "BATTERY_ORB");
        Map<String, String> librarySwaps = Map.of("OWL_FEATHER_QUILL", "GALAXY_STAFF", "BATTERY_ORB", "WATER_BALLOON_ORB",
                "EMBER_RING", "GOLD_NUGGET_RING");
        Map<Stage, List<String>> gear = new EnumMap<>(Stage.class);
        fireGear.forEach((stage, items) -> gear.put(stage, items.stream()
                .map(code -> (stage == Stage.LIBRARY ? librarySwaps : swaps).getOrDefault(code, code))
                .toList()));
        return gear;
    }

    static Build bleedingRogue() {
        Build rogue = builds().getLast();
        return new Build(rogue.characterClass(), rogue.pointPattern(),
                List.of(Talent.EXTRA_CHONK, Talent.IN_THE_SHADOW, Talent.SNEAKY_STAB, Talent.SHANK, Talent.BACKSTAB,
                        Talent.QUICK_PAWS, Talent.DOUBLE_TAP, Talent.CRITICAL_BORK),
                rogue.gear(), rogue.tactics());
    }

    @Test
    void everyClassWinsEveryFightButNotForFree() {
        List<Outcome> outcomes = new ArrayList<>();
        for (Scenario scenario : scenarios()) {
            for (Build build : builds()) {
                outcomes.add(simulate(scenario, build));
            }
        }
        String report = report(outcomes);
        System.out.println(report);

        SoftAssertions softly = new SoftAssertions();
        for (Outcome outcome : outcomes) {
            softly.assertThat(outcome.winRate())
                    .as("%s as %s%n%s", outcome.scenario().name(), outcome.build().characterClass(), report)
                    .isBetween(outcome.scenario().minWin(), outcome.scenario().maxWin());
        }
        softly.assertAll();
    }

    @Test
    void grimoireMakesTheLichEasierButNotFree() {
        Scenario lich = scenarios().stream()
                .filter(scenario -> scenario.foes().equals(List.of("LICH_DOGE")))
                .findFirst().orElseThrow();
        Build mage = builds().stream()
                .filter(build -> build.characterClass() == CharacterClass.MAGE)
                .findFirst().orElseThrow();
        Map<Stage, List<String>> gear = new EnumMap<>(mage.gear());
        gear.put(Stage.LIBRARY, List.of("MUCH_WOW_GRIMOIRE", "WIZARD_HAT", "STARRY_ROBE", "MANA_CRYSTAL_AMULET",
                "SQUEAKY_ORB", "GARDENING_GLOVES", "SLIPPERS_OF_SILENCE", "EMBER_RING"));
        Build legendary = new Build(mage.characterClass(), mage.pointPattern(), mage.talentPath(), gear, mage.tactics());

        double quill = simulate(lich, mage).winRate();
        double grimoire = simulate(lich, legendary).winRate();
        System.out.printf("Lich Doge as MAGE: quill %.0f%%, grimoire %.0f%%%n", quill * 100, grimoire * 100);

        assertThat(grimoire).isGreaterThan(quill + 0.05).isLessThan(0.97);
    }

    @Test
    void bleedingRogueIsAnotherWayThroughTheWholeGame() {
        Build bleeding = bleedingRogue();
        StringBuilder report = new StringBuilder("\n| Scenario | Lvl | Poison rogue | Bleeding rogue |\n|---|---|---|---|\n");
        SoftAssertions softly = new SoftAssertions();
        for (Scenario scenario : scenarios()) {
            Outcome shadow = simulate(scenario, builds().getLast());
            Outcome bleed = simulate(scenario, bleeding);
            report.append(String.format(Locale.ROOT, "| %s | %d | %.0f%% | %.0f%% |%n", scenario.name(),
                    scenario.level(), shadow.winRate() * 100, bleed.winRate() * 100));
            softly.assertThat(bleed.winRate())
                    .as("%s as the bleeding rogue", scenario.name())
                    .isBetween(scenario.minWin(), scenario.maxWin());
        }
        System.out.println(report);
        softly.assertAll();
    }

    @Test
    void newPlaystylesAlsoClearTheWholeGame() {
        List<Build> playstyles = List.of(breakerWarrior(), rankedWarrior(), stormMage());
        StringBuilder report = new StringBuilder("\n| Scenario | Lvl | Breaker | Ranked Bonk | Storm mage |\n")
                .append("|---|---|---|---|---|\n");
        SoftAssertions softly = new SoftAssertions();
        List<String> names = List.of("breaker warrior", "ranked warrior", "storm mage");
        for (Scenario scenario : scenarios()) {
            report.append(String.format(Locale.ROOT, "| %s | %d |", scenario.name(), scenario.level()));
            for (int i = 0; i < playstyles.size(); i++) {
                Outcome outcome = simulate(scenario, playstyles.get(i));
                report.append(String.format(Locale.ROOT, " %.0f%% |", outcome.winRate() * 100));
                softly.assertThat(outcome.winRate())
                        .as("%s as the %s", scenario.name(), names.get(i))
                        .isBetween(Math.max(0.0, scenario.minWin() - PLAYSTYLE_FLOOR_SLACK),
                                Math.min(1.0, scenario.maxWin() + PLAYSTYLE_SLACK));
            }
            report.append('\n');
        }
        System.out.println(report);
        softly.assertAll();
    }

    @Test
    void stilettoMakesTheBankerEasierButNotFree() {
        Scenario banker = scenarios().stream()
                .filter(scenario -> scenario.foes().equals(List.of("BANKER_DOGE")))
                .findFirst().orElseThrow();
        Build rogue = builds().stream()
                .filter(build -> build.characterClass() == CharacterClass.ROGUE)
                .findFirst().orElseThrow();
        Build shiv = withLibraryGear(rogue, "BOOKMARK_SHIV", "BANDIT_MASK", "SHADOW_CLOAK", "MANA_CRYSTAL_AMULET",
                "SLEEVE_SHIV", "PICKPOCKET_GLOVES", "SNOW_STALKER_BOOTS", "GYM_MEMBERSHIP_RING");
        Build stiletto = withLibraryGear(rogue, "MUCH_SNEAK_STILETTO", "BANDIT_MASK", "SHADOW_CLOAK",
                "MANA_CRYSTAL_AMULET", "SLEEVE_SHIV", "PICKPOCKET_GLOVES", "SNOW_STALKER_BOOTS", "GYM_MEMBERSHIP_RING");

        double before = simulate(banker, shiv).winRate();
        double after = simulate(banker, stiletto).winRate();
        System.out.printf("Banker Doge as ROGUE: shiv %.0f%%, stiletto %.0f%%%n", before * 100, after * 100);

        assertThat(after).isGreaterThan(before + 0.05).isLessThan(0.97);
    }

    @Test
    void legendaryBonkMakesTheBankerEasierButNotFree() {
        Scenario banker = scenarioAgainst("BANKER_DOGE");
        Build warrior = builds().getFirst();
        Build pickaxe = withLibraryGear(warrior, "GOLDEN_PICKAXE", "STONKS_HELMET", "BUFF_HARNESS",
                "MANA_CRYSTAL_AMULET", "PROSPECTOR_GAUNTLETS", "GUARD_BOOTS", "GYM_MEMBERSHIP_RING");
        Build bonk = withLibraryGear(warrior, "LEGENDARY_BONK", "STONKS_HELMET", "BUFF_HARNESS",
                "MANA_CRYSTAL_AMULET", "PROSPECTOR_GAUNTLETS", "GUARD_BOOTS", "GYM_MEMBERSHIP_RING");

        double before = simulate(banker, pickaxe).winRate();
        double after = simulate(banker, bonk).winRate();
        System.out.printf("Banker Doge as WARRIOR: pickaxe %.0f%%, legendary bonk %.0f%%%n", before * 100,
                after * 100);

        assertThat(after).isGreaterThan(before + 0.05).isLessThan(0.97);
    }

    @Test
    void ringOfFourElementsMakesTheStormHitHarder() {
        Scenario lich = scenarioAgainst("LICH_DOGE");
        Build storm = stormMage();
        List<String> nugget = storm.gear().get(Stage.LIBRARY);
        List<String> ring = nugget.stream()
                .map(code -> code.equals("GOLD_NUGGET_RING") ? "RING_OF_FOUR_ELEMENTS" : code)
                .toList();

        double before = simulate(lich, withLibraryGear(storm, nugget.toArray(String[]::new))).winRate();
        double after = simulate(lich, withLibraryGear(storm, ring.toArray(String[]::new))).winRate();
        System.out.printf("Lich Doge as the storm mage: nugget ring %.0f%%, four elements %.0f%%%n", before * 100,
                after * 100);

        assertThat(after).isGreaterThan(before + 0.03).isLessThan(0.97);
    }

    private static Scenario scenarioAgainst(String foe) {
        return scenarios().stream()
                .filter(scenario -> scenario.foes().equals(List.of(foe)))
                .findFirst().orElseThrow();
    }

    private static Build withLibraryGear(Build build, String... items) {
        Map<Stage, List<String>> gear = new EnumMap<>(build.gear());
        gear.put(Stage.LIBRARY, List.of(items));
        return new Build(build.characterClass(), build.pointPattern(), build.talentPath(), gear, build.tactics());
    }

    record Hero(CombatStats stats, Map<String, Integer> ranks, int physicalBonus, int magicBonus,
                Map<Element, Integer> elementBonus, Map<Perk, Integer> perks, int hiddenTurns, Loadout loadout) {
    }

    Outcome simulate(Scenario scenario, Build build) {
        Set<Talent> known = talents(build, scenario.level());
        Hero hero = hero(scenario, build, known);
        Set<Talent> usable = known.stream()
                .filter(talent -> !talent.isActive() || hero.loadout().allows(SkillType.valueOf(talent.name()).skill()))
                .collect(Collectors.toSet());
        SkillType root = SkillType.valueOf(build.characterClass().skillTree().root().name());
        List<Enemy> foes = scenario.foes().stream().map(code -> enemies.findById(code).orElseThrow()).toList();
        Random rng = new Random((scenario.name() + build.characterClass()).hashCode());
        int wins = 0;
        long hpLeft = 0;
        for (int fight = 0; fight < FIGHTS; fight++) {
            Combatant player = new Combatant("Cheems", hero.stats())
                    .fueledBy(build.characterClass().resourcePool())
                    .withRanks(hero.ranks())
                    .withDamageBonus(DamageType.PHYSICAL, hero.physicalBonus())
                    .withDamageBonus(DamageType.MAGIC, hero.magicBonus());
            hero.elementBonus().forEach(player::withElementBonus);
            hero.perks().forEach(player::withPerk);
            if (hero.hiddenTurns() > 0) {
                player.afflict(StatusEffect.hidden(hero.hiddenTurns(), 30));
            }
            List<Combatant> combatants = new ArrayList<>();
            PerEnemyAi ai = new PerEnemyAi();
            for (int i = 0; i < foes.size(); i++) {
                Combatant foe = new Combatant(foes.get(i).getName() + " " + i,
                        foes.get(i).stats().scaled(scenario.powerPercent()));
                if (foes.get(i).isBoss()) {
                    foe.asBoss();
                }
                combatants.add(foe);
                ai.assign(foe, foes.get(i).ai());
            }
            Summoner summoner = code -> {
                Enemy fan = enemies.findById(code).orElseThrow();
                Combatant newcomer = new Combatant(fan.getName(), fan.stats().scaled(scenario.powerPercent()));
                ai.assign(newcomer, fan.ai());
                combatants.add(newcomer);
                return newcomer;
            };
            Battle battle = new Battle(player, combatants, ai, rng, summoner, false);
            int round = 0;
            while (battle.getStatus() == BattleStatus.PLAYER_TURN && round < MAX_ROUNDS) {
                Combatant target = weakest(combatants);
                int living = (int) combatants.stream().filter(Combatant::isAlive).count();
                SkillType skill = build.tactics().choose(usable, player, target, living);
                boolean geared = hero.loadout().allows(skill.skill());
                if (!geared || !player.canAfford(skill.skill().costFor(player))) {
                    skill = root;
                }
                battle.act(skill.skill(), target);
                round++;
            }
            if (battle.getStatus() == BattleStatus.VICTORY) {
                wins++;
                hpLeft += player.getHp() * 100L / hero.stats().maxHp();
            }
        }
        return new Outcome(scenario, build, hero.stats(), wins / (double) FIGHTS,
                wins == 0 ? 0 : hpLeft / (double) wins);
    }

    private Hero hero(Scenario scenario, Build build, Set<Talent> known) {
        ScalingProfile profile = build.characterClass().profile();
        Attributes attributes = profile.startingAttributes();
        int points = 2 * (scenario.level() - 1);
        for (int i = 0; i < points; i++) {
            attributes = attributes.plus(build.pointPattern().get(i % build.pointPattern().size()), 1);
        }
        SkillTree tree = build.characterClass().skillTree();
        StatBonus bonus = tree.statBonus(known);
        Map<PassiveEffect, Integer> percents = new EnumMap<>(PassiveEffect.class);
        for (PassiveEffect effect : PassiveEffect.values()) {
            percents.put(effect, tree.percentBonus(effect, known));
        }
        boolean twoHanded = false;
        Optional<OffHandKind> offHand = Optional.empty();
        Set<Element> elements = EnumSet.noneOf(Element.class);
        for (String code : build.gear().get(scenario.stage())) {
            Item item = items.findById(code).orElseThrow();
            bonus = bonus.plus(item.bonus());
            for (Passive passive : item.passives()) {
                bonus = bonus.plus(passive.statBonus());
                percents.merge(passive.effect(), passive.amount(), Integer::sum);
            }
            twoHanded |= item.isTwoHanded();
            if (item.getSlot() == EquipmentSlot.WEAPON || item.getSlot() == EquipmentSlot.OFF_HAND) {
                elements.addAll(item.elements());
            }
            if (item.offHandKind().isPresent()) {
                offHand = item.offHandKind();
            }
        }
        int all = percents.get(PassiveEffect.ALL_RESIST);
        Resistances resistances = Resistances.clamped(all + percents.get(PassiveEffect.FIRE_RESIST),
                all + percents.get(PassiveEffect.WATER_RESIST), all + percents.get(PassiveEffect.EARTH_RESIST),
                all + percents.get(PassiveEffect.LIGHTNING_RESIST));
        CombatStats stats = profile.combatStats(attributes.plus(bonus.attributes()), bonus.combat())
                .withResistances(resistances);
        return new Hero(stats, ranks(build, scenario.level()), percents.get(PassiveEffect.PHYSICAL_DAMAGE_PERCENT),
                percents.get(PassiveEffect.MAGIC_DAMAGE_PERCENT),
                elementBonuses(percents), perks(percents), percents.get(PassiveEffect.START_HIDDEN_TURNS),
                new Loadout(twoHanded, twoHanded ? Optional.empty() : offHand, elements));
    }

    private static Map<Perk, Integer> perks(Map<PassiveEffect, Integer> percents) {
        Map<Perk, Integer> perks = new EnumMap<>(Perk.class);
        for (PassiveEffect effect : PassiveEffect.values()) {
            effect.perk().ifPresent(perk -> perks.merge(perk, percents.get(effect), Integer::sum));
        }
        return perks;
    }

    private static Map<Element, Integer> elementBonuses(Map<PassiveEffect, Integer> percents) {
        Map<Element, Integer> bonuses = new EnumMap<>(Element.class);
        for (Element element : Element.values()) {
            bonuses.put(element, percents.get(PassiveEffect.damageOf(element)));
        }
        return bonuses;
    }

    private static List<Talent> path(Build build, int level) {
        return build.talentPath().subList(0, Math.min(level - 1, build.talentPath().size()));
    }

    private static Set<Talent> talents(Build build, int level) {
        Set<Talent> learned = EnumSet.of(build.characterClass().skillTree().root());
        learned.addAll(path(build, level));
        return learned;
    }

    private static Map<String, Integer> ranks(Build build, int level) {
        Talent root = build.characterClass().skillTree().root();
        Map<String, Integer> ranks = new HashMap<>();
        for (Talent talent : path(build, level)) {
            ranks.merge(talent.name(), talent == root ? 2 : 1, Integer::sum);
        }
        ranks.values().removeIf(rank -> rank < 2);
        return ranks;
    }

    private static Map<Stage, List<String>> gear(List<String> starter, List<String> basement, List<String> tower,
                                                 List<String> mountain, List<String> library,
                                                 List<String> endgame) {
        Map<Stage, List<String>> gear = new EnumMap<>(Stage.class);
        gear.put(Stage.STARTER, starter);
        gear.put(Stage.BASEMENT, basement);
        gear.put(Stage.TOWER, tower);
        gear.put(Stage.MOUNTAIN, mountain);
        gear.put(Stage.LIBRARY, library);
        gear.put(Stage.ENDGAME, endgame);
        return gear;
    }

    private static Combatant weakest(List<Combatant> foes) {
        return foes.stream().filter(Combatant::isAlive)
                .min((a, b) -> Integer.compare(a.getHp(), b.getHp()))
                .orElseThrow();
    }

    private static int estimate(Combatant player, Combatant target, double multiplier, DamageType type) {
        return (int) (player.getStats().attack(type) * multiplier) - target.getStats().defense(type);
    }

    static SkillType warriorTactics(Set<Talent> known, Combatant player, Combatant target, int livingFoes) {
        if (known.contains(Talent.BITE) && target.getHp() <= estimate(player, target, 1.6, DamageType.PHYSICAL)) {
            return SkillType.BITE;
        }
        if (known.contains(Talent.BONKING_SPIN) && livingFoes >= 3) {
            return SkillType.BONKING_SPIN;
        }
        return SkillType.BONK;
    }

    static SkillType mageTactics(Set<Talent> known, Combatant player, Combatant target, int livingFoes) {
        boolean finishing = target.getHp() <= estimate(player, target, 0.9, DamageType.MAGIC);
        if (known.contains(Talent.MANA_NAP) && !finishing && !player.has(StatusType.DROWSY)
                && player.getHp() * 100 < player.getStats().maxHp() * 35) {
            return SkillType.MANA_NAP;
        }
        if (known.contains(Talent.FLAME_CIRCLE) && livingFoes >= 3) {
            return SkillType.FLAME_CIRCLE;
        }
        if (known.contains(Talent.THUNDER_STRIKE) && !finishing) {
            return SkillType.THUNDER_STRIKE;
        }
        if (known.contains(Talent.FIRE_BREATH) && !finishing && !target.has(StatusType.BURN)) {
            return SkillType.FIRE_BREATH;
        }
        return SkillType.STAFF_HIT;
    }

    static SkillType breakerTactics(Set<Talent> known, Combatant player, Combatant target, int livingFoes) {
        int bonk = estimate(player, target, 1.0, DamageType.PHYSICAL);
        if (known.contains(Talent.RAGE) && !player.has(StatusType.RAGE) && target.getHp() > 3 * bonk) {
            return SkillType.RAGE;
        }
        if (known.contains(Talent.BONKING_SPIN) && livingFoes >= 3) {
            return SkillType.BONKING_SPIN;
        }
        if (known.contains(Talent.BREAKTHROUGH) && !target.has(StatusType.ARMOR_SHRED)
                && target.getStats().physicalDefense() >= 3 && target.getHp() > 2 * bonk) {
            return SkillType.BREAKTHROUGH;
        }
        if (known.contains(Talent.BITE) && target.getHp() <= estimate(player, target, 1.6, DamageType.PHYSICAL)) {
            return SkillType.BITE;
        }
        return SkillType.BONK;
    }

    static SkillType stormTactics(Set<Talent> known, Combatant player, Combatant target, int livingFoes) {
        boolean wet = target.has(StatusType.WET);
        boolean soakable = target.getStats().resistances().water() < 25
                && !(target.isBoss() && target.has(StatusType.SHOCKED));
        boolean finishing = target.getHp() <= estimate(player, target, 1.0, DamageType.MAGIC);
        if (known.contains(Talent.CHAIN_LIGHTNING) && wet && livingFoes >= 2) {
            return SkillType.CHAIN_LIGHTNING;
        }
        boolean dryStrike = (!known.contains(Talent.WATER_SPLASH) || !soakable) && !finishing;
        if (known.contains(Talent.THUNDER_STRIKE) && (wet || dryStrike)) {
            return SkillType.THUNDER_STRIKE;
        }
        if (known.contains(Talent.STORM) && livingFoes >= 3 && !wet && soakable) {
            return SkillType.STORM;
        }
        if (known.contains(Talent.WATER_SPLASH) && !wet && soakable && !finishing) {
            return SkillType.WATER_SPLASH;
        }
        return SkillType.STAFF_HIT;
    }

    static SkillType rogueTactics(Set<Talent> known, Combatant player, Combatant target, int livingFoes) {
        boolean hidden = player.has(StatusType.HIDDEN);
        int debuffs = target.debuffs().size();
        int stab = estimate(player, target, 1.2, DamageType.PHYSICAL);
        if (known.contains(Talent.BACKSTAB) && hidden && debuffs > 0) {
            return SkillType.BACKSTAB;
        }
        if (known.contains(Talent.SNEAKY_STAB) && hidden) {
            return SkillType.SNEAKY_STAB;
        }
        if (known.contains(Talent.FLASH_BANG) && livingFoes >= 3 && !target.has(StatusType.BLIND)) {
            return SkillType.FLASH_BANG;
        }
        if (known.contains(Talent.TOXIC_FLASK) && livingFoes >= 2 && !target.has(StatusType.POISON)) {
            return SkillType.TOXIC_FLASK;
        }
        if (known.contains(Talent.SHANK) && !target.has(StatusType.BLEED) && target.getHp() > 2 * stab) {
            return SkillType.SHANK;
        }
        boolean ambush = known.contains(Talent.SNEAKY_STAB) || known.contains(Talent.BACKSTAB);
        if (known.contains(Talent.IN_THE_SHADOW) && ambush && !hidden && target.getHp() > 2 * stab) {
            return SkillType.IN_THE_SHADOW;
        }
        if (known.contains(Talent.BACKSTAB) && debuffs > 0) {
            return SkillType.BACKSTAB;
        }
        if (known.contains(Talent.DOUBLE_TAP)) {
            return SkillType.DOUBLE_TAP;
        }
        return known.contains(Talent.SNEAKY_STAB) ? SkillType.SNEAKY_STAB : SkillType.CLAW_SWIPE;
    }

    static String report(List<Outcome> outcomes) {
        StringBuilder table = new StringBuilder("\n| Scenario | Lvl | Warrior | Mage | Rogue | Target |\n")
                .append("|---|---|---|---|---|---|\n");
        for (Scenario scenario : scenarios()) {
            List<Outcome> row = outcomes.stream().filter(outcome -> outcome.scenario().equals(scenario)).toList();
            table.append(String.format(Locale.ROOT, "| %s | %d |", scenario.name(), scenario.level()));
            for (Outcome outcome : row) {
                table.append(String.format(Locale.ROOT, " %.0f%% (%.0f%% HP) |", outcome.winRate() * 100,
                        outcome.hpLeft()));
            }
            table.append(String.format(Locale.ROOT, " %.0f-%.0f%% |%n", scenario.minWin() * 100,
                    scenario.maxWin() * 100));
        }
        return table.toString();
    }
}
