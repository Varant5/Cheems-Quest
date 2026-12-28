package com.cheemsquest.persistence;

import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.dungeon.DungeonBlueprint;
import com.cheemsquest.engine.dungeon.RoomType;
import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.random.WeightedTable;
import com.cheemsquest.engine.skill.SkillType;
import com.cheemsquest.engine.world.Direction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class PersistenceTest {

    @Autowired
    private LocationRepository locations;

    @Autowired
    private EnemyRepository enemies;

    @Autowired
    private DungeonRepository dungeons;

    @Autowired
    private PlayerRepository players;

    @Autowired
    private GameCharacterRepository characters;

    @Autowired
    private TestEntityManager em;

    @Test
    void seedsTheWorld() {
        assertThat(locations.count()).isEqualTo(25);
        assertThat(enemies.count()).isEqualTo(23);
    }

    @Test
    void dungeonTemplateBecomesAnEngineBlueprint() {
        DungeonBlueprint blueprint = dungeons.findById("BONK_MINES").orElseThrow().blueprint();

        assertThat(blueprint.layers()).isEqualTo(6);
        assertThat(blueprint.boss()).isEqualTo("GOLD_DIGGER_DOGE");
        assertThat(blueprint.roomTypes().entries())
                .extracting(WeightedTable.Entry::value, WeightedTable.Entry::weight)
                .containsExactly(tuple(RoomType.FIGHT, 5), tuple(RoomType.ELITE, 2),
                        tuple(RoomType.TREASURE, 2), tuple(RoomType.REST, 1));
        assertThat(blueprint.enemies().entries())
                .extracting(WeightedTable.Entry::value, WeightedTable.Entry::weight)
                .containsExactly(tuple("CAVE_BAT_SHIBE", 3), tuple("MOUNTAIN_GOAT_DOGE", 2));
    }

    @Test
    void locationExitsLeadToOtherLocations() {
        Location forest = locations.findById("WOW_FOREST").orElseThrow();

        assertThat(forest.getExits()).containsOnlyKeys(Direction.NORTH, Direction.SOUTH, Direction.WEST);
        assertThat(forest.exit(Direction.NORTH)).get().extracting(Location::getCode).isEqualTo("BUFF_DOGE_RECEPTION");
        assertThat(forest.exit(Direction.EAST)).isEmpty();
    }

    @Test
    void safehousesAreSafeAndTheDoghouseIsOne() {
        List<Location> safehouses = locations.findAll().stream().filter(Location::isSafehouse).toList();

        assertThat(safehouses).extracting(Location::getCode).containsExactlyInAnyOrder(
                "CHEEMS_DOGHOUSE", "BUFF_DOGE_RECEPTION", "MONKS_NOOK", "VILLAGE_SQUARE", "HERMITS_HUT");
        assertThat(safehouses).allSatisfy(safehouse -> assertThat(safehouse.isSafe())
                .as("%s has no encounters", safehouse.getCode()).isTrue());
    }

    @Test
    void everyExitHasASceneHotspot() {
        for (Location location : locations.findAll()) {
            assertThat(location.getHotspots().keySet())
                    .as("hotspots of %s", location.getCode())
                    .isEqualTo(location.getExits().keySet());
        }
    }

    @Test
    void sceneFeaturesMatchWhatTheLocationOffers() {
        Set<String> entrances = dungeons.findAll().stream()
                .map(dungeon -> dungeon.getEntrance().getCode())
                .collect(Collectors.toSet());
        for (Location location : locations.findAll()) {
            Set<SceneFeature> expected = EnumSet.noneOf(SceneFeature.class);
            if (location.hasShop()) expected.add(SceneFeature.SHOP);
            if (location.hasWorkbench()) expected.add(SceneFeature.WORKBENCH);
            if (entrances.contains(location.getCode())) expected.add(SceneFeature.DUNGEON);
            if (location.healPricePerHp().isPresent()) expected.add(SceneFeature.HEALER);
            assertThat(location.getFeatures().keySet())
                    .as("scene features of %s", location.getCode())
                    .isEqualTo(expected);
        }
    }

    @Test
    void locationSpawnsReferenceEnemiesWithWeights() {
        Location basement = locations.findById("KARENS_BASEMENT").orElseThrow();

        assertThat(basement.getSpawns())
                .extracting(spawn -> spawn.getEnemy().getCode(), SpawnEntry::getWeight)
                .containsExactlyInAnyOrder(tuple("KAREN_DOGE", 3), tuple("LIL_DOGE", 1));
    }

    @Test
    void enemyHasStatsAndWeightedSkills() {
        Enemy buffDoge = enemies.findById("BUFF_DOGE").orElseThrow();

        assertThat(buffDoge.stats()).isEqualTo(new CombatStats(155, 16, 8, 5, 8, 0, 5));
        assertThat(buffDoge.getSkills())
                .extracting(EnemySkill::getPhase, EnemySkill::getSkill, EnemySkill::getWeight)
                .containsExactlyInAnyOrder(
                        tuple(1, SkillType.BONK, 3),
                        tuple(1, SkillType.FLEX, 2),
                        tuple(1, SkillType.PROTEIN_SHAKE, 1),
                        tuple(2, SkillType.LEG_DAY_STOMP, 2),
                        tuple(2, SkillType.FLEX, 2),
                        tuple(2, SkillType.BONK, 1),
                        tuple(2, SkillType.PROTEIN_SHAKE, 1));
        assertThat(buffDoge.phaseAt(70, 140)).isEqualTo(2);
    }

    @Test
    void savesAndReloadsCharacter() {
        Player player = players.save(new Player("cheems_fan", "{noop}secret"));
        Location doghouse = locations.getReferenceById("CHEEMS_DOGHOUSE");
        GameCharacter cheems = characters.save(new GameCharacter(player, "Cheems", CharacterClass.WARRIOR, doghouse));
        em.flush();
        em.clear();

        GameCharacter reloaded = characters.findById(cheems.getId()).orElseThrow();

        assertThat(reloaded.getName()).isEqualTo("Cheems");
        assertThat(reloaded.getLevel()).isEqualTo(1);
        assertThat(reloaded.getCurrentHp()).isEqualTo(60);
        assertThat(reloaded.getLocation().getCode()).isEqualTo("CHEEMS_DOGHOUSE");
        assertThat(reloaded.visitedLocationCodes()).containsExactly("CHEEMS_DOGHOUSE");
        assertThat(reloaded.getPlayer().getUsername()).isEqualTo("cheems_fan");
    }

    @Test
    void usernamesAreUnique() {
        players.saveAndFlush(new Player("doge", "{noop}secret"));

        assertThatThrownBy(() -> players.saveAndFlush(new Player("doge", "{noop}secret")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
