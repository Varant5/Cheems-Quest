package com.cheemsquest.persistence;

import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.dungeon.RoomType;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.skill.SkillType;
import com.cheemsquest.engine.skilltree.Talent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class ArtCoverageTest {

    private static final Path IMAGES = Path.of("src/main/resources/static/assets/img");
    private static final Path SCRIPT = Path.of("src/main/resources/static/assets/js/config.js");
    private static final Pattern POSE = Pattern.compile(":\\s*\"([a-z0-9_]+)\"");

    @Autowired
    private ItemRepository items;

    @Autowired
    private EnemyRepository enemies;

    @Autowired
    private LocationRepository locations;

    @Autowired
    private NpcRepository npcs;

    @Autowired
    private DungeonRepository dungeons;

    @Test
    void everyItemHasAnIcon() {
        assertThat(missing("items", items.findAll().stream().map(Item::getCode))).isEmpty();
    }

    @Test
    void everyEnemyHasAPicture() {
        assertThat(missing("enemies", enemies.findAll().stream().map(Enemy::getCode))).isEmpty();
    }

    @Test
    void everyLocationHasAScene() {
        assertThat(missing("locations", locations.findAll().stream().map(Location::getCode))).isEmpty();
    }

    @Test
    void everyNpcHasAPortrait() {
        assertThat(missing("npc", npcs.findAll().stream().map(npc -> npc.getCode() + "_portrait"))).isEmpty();
    }

    @Test
    void everyDungeonHasAnEntranceAndAScene() {
        assertThat(missing("dungeons", dungeons.findAll().stream()
                .flatMap(dungeon -> Stream.of(dungeon.getCode() + "_entrance", dungeon.getCode() + "_scene"))))
                .isEmpty();
    }

    @Test
    void everyTalentAndPlayerSkillHasAnIcon() {
        Stream<String> talents = Arrays.stream(Talent.values()).map(Enum::name);
        Stream<String> skills = Arrays.stream(SkillType.values()).filter(SkillType::isPlayerSkill).map(Enum::name);
        assertThat(missing("skills", Stream.concat(talents, skills).distinct())).isEmpty();
    }

    @Test
    void everyStatusRoomAndAttributeHasAnIcon() {
        assertThat(missing("statuses", names(StatusType.values()))).isEmpty();
        assertThat(missing("rooms", names(RoomType.values()))).isEmpty();
        assertThat(missing("attributes", names(Attribute.values()))).isEmpty();
    }

    @Test
    void everyBossPoseHasASprite() throws IOException {
        String script = Files.readString(SCRIPT);
        int start = script.indexOf("export const ENEMY_POSES = {");
        String poses = script.substring(start, script.indexOf("\n};", start));
        assertThat(missing("animations", POSE.matcher(poses).results().map(match -> match.group(1)))).isEmpty();
    }

    private static Stream<String> names(Enum<?>[] values) {
        return Arrays.stream(values).map(Enum::name);
    }

    private static Collection<String> missing(String folder, Stream<String> codes) {
        List<String> files = codes.map(code -> folder + "/" + code.toLowerCase(Locale.ROOT) + ".webp").toList();
        assertThat(files).isNotEmpty();
        return files.stream().filter(file -> !Files.isRegularFile(IMAGES.resolve(file))).toList();
    }
}
