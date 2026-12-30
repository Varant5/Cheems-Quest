package com.cheemsquest.persistence;

import com.cheemsquest.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class ScenePathsTest {

    private static final Path PATHS = Path.of("src/main/resources/static/assets/scene-paths.js");
    private static final Pattern LOCATION = Pattern.compile("^ {4}([A-Z_]+): \\{", Pattern.MULTILINE);
    private static final Pattern NODES = Pattern.compile("nodes: \\{(.*?)}", Pattern.DOTALL);
    private static final Pattern NODE = Pattern.compile("(\\w+): \\[(-?[\\d.]+), (-?[\\d.]+)]");
    private static final Pattern LINK = Pattern.compile("\\[\"(\\w+)\", \"(\\w+)\"]");
    private static final Pattern SPOTS = Pattern.compile("spots: \\{(.*?)}", Pattern.DOTALL);
    private static final Pattern SPOT = Pattern.compile("(\\w+): \"(\\w+)\"");
    private static final Pattern HOME = Pattern.compile("home: \"(\\w+)\"");
    private static final double SCENE_WIDTH = 16;
    private static final double SCENE_HEIGHT = 9;
    private static final double FARTHEST_FROM_ROAD = 0.35 * 100 * SCENE_HEIGHT;

    private static Map<String, Graph> graphs;

    @Autowired
    private LocationRepository locations;

    @Autowired
    private NpcRepository npcs;

    record Point(double x, double y) {

        double distanceTo(Point other) {
            return Math.hypot((x - other.x) * SCENE_WIDTH, (y - other.y) * SCENE_HEIGHT);
        }

        static Point of(ScenePoint point) {
            return new Point(point.getX().doubleValue(), point.getY().doubleValue());
        }
    }

    record Graph(Map<String, Point> nodes, List<List<String>> links, Map<String, String> spots, String home) {

        double distanceFromRoad(Point point) {
            double best = Double.MAX_VALUE;
            for (List<String> link : links) {
                Point from = nodes.get(link.get(0));
                Point to = nodes.get(link.get(1));
                if (from == null || to == null) {
                    continue;
                }
                double dx = (to.x() - from.x()) * SCENE_WIDTH;
                double dy = (to.y() - from.y()) * SCENE_HEIGHT;
                double length = dx * dx + dy * dy;
                double t = length == 0 ? 0
                        : (((point.x() - from.x()) * SCENE_WIDTH) * dx + ((point.y() - from.y()) * SCENE_HEIGHT) * dy) / length;
                t = Math.max(0, Math.min(1, t));
                best = Math.min(best, point.distanceTo(new Point(from.x() + (to.x() - from.x()) * t,
                        from.y() + (to.y() - from.y()) * t)));
            }
            return best;
        }

        Set<String> reachableFrom(String start) {
            Set<String> seen = new HashSet<>(Set.of(start));
            ArrayDeque<String> queue = new ArrayDeque<>(seen);
            while (!queue.isEmpty()) {
                String name = queue.poll();
                for (List<String> link : links) {
                    if (link.contains(name)) {
                        String next = link.get(0).equals(name) ? link.get(1) : link.get(0);
                        if (seen.add(next)) {
                            queue.add(next);
                        }
                    }
                }
            }
            return seen;
        }
    }

    @BeforeAll
    static void readScenePaths() throws IOException {
        String script = Files.readString(PATHS);
        Matcher location = LOCATION.matcher(script);
        List<Integer> starts = new ArrayList<>();
        List<String> codes = new ArrayList<>();
        while (location.find()) {
            starts.add(location.start());
            codes.add(location.group(1));
        }
        graphs = new LinkedHashMap<>();
        for (int i = 0; i < codes.size(); i++) {
            String block = script.substring(starts.get(i), i + 1 < starts.size() ? starts.get(i + 1) : script.length());
            graphs.put(codes.get(i), parse(block));
        }
    }

    private static Graph parse(String block) {
        Map<String, Point> nodes = new LinkedHashMap<>();
        Matcher nodeBlock = NODES.matcher(block);
        assertThat(nodeBlock.find()).as("nodes in %s", block.lines().findFirst().orElse("")).isTrue();
        Matcher node = NODE.matcher(nodeBlock.group(1));
        while (node.find()) {
            nodes.put(node.group(1), new Point(Double.parseDouble(node.group(2)), Double.parseDouble(node.group(3))));
        }
        String rest = block.substring(nodeBlock.end());
        List<List<String>> links = LINK.matcher(rest.substring(rest.indexOf("links:"))).results()
                .map(match -> List.of(match.group(1), match.group(2)))
                .toList();
        Map<String, String> spots = new LinkedHashMap<>();
        Matcher spotBlock = SPOTS.matcher(block);
        if (spotBlock.find()) {
            SPOT.matcher(spotBlock.group(1)).results().forEach(match -> spots.put(match.group(1), match.group(2)));
        }
        Matcher home = HOME.matcher(block);
        return new Graph(nodes, links, spots, home.find() ? home.group(1) : null);
    }

    @Test
    void everyLocationHasExactlyOneRoadGraph() {
        Set<String> codes = locations.findAll().stream().map(Location::getCode).collect(Collectors.toSet());

        assertThat(graphs.keySet()).containsExactlyInAnyOrderElementsOf(codes);
    }

    @Test
    void graphsAreWellFormed() {
        graphs.forEach((code, graph) -> {
            assertThat(graph.nodes()).as("nodes of %s", code).isNotEmpty();
            assertThat(graph.nodes().values()).as("nodes of %s lie on the scene", code)
                    .allSatisfy(point -> {
                        assertThat(point.x()).isBetween(0.0, 100.0);
                        assertThat(point.y()).isBetween(0.0, 100.0);
                    });
            assertThat(graph.links()).as("links of %s", code).isNotEmpty()
                    .allSatisfy(link -> assertThat(graph.nodes()).containsKeys(link.get(0), link.get(1)));
            String first = graph.nodes().keySet().iterator().next();
            assertThat(graph.reachableFrom(first)).as("every node of %s is connected", code)
                    .containsExactlyInAnyOrderElementsOf(graph.nodes().keySet());
            if (graph.home() != null) {
                assertThat(graph.nodes()).as("home of %s", code).containsKey(graph.home());
            }
            assertThat(graph.spots().values()).as("spots of %s", code)
                    .allSatisfy(node -> assertThat(graph.nodes()).containsKey(node));
        });
    }

    @Test
    void everySceneMarkerSitsNearTheRoad() {
        List<String> stranded = new ArrayList<>();
        for (Location location : locations.findAll()) {
            Graph graph = graphs.get(location.getCode());
            if (graph == null) {
                continue;
            }
            markers(location).forEach((key, point) -> {
                Point spot = graph.nodes().get(graph.spots().get(key));
                double distance = spot == null ? graph.distanceFromRoad(point) : point.distanceTo(spot);
                if (distance > FARTHEST_FROM_ROAD) {
                    stranded.add("%s %s is %.0f%% of the scene height from the road"
                            .formatted(location.getCode(), key, distance / SCENE_HEIGHT));
                }
            });
        }

        assertThat(stranded).isEmpty();
    }

    @Test
    void spotsNameRealMarkers() {
        for (Location location : locations.findAll()) {
            Graph graph = graphs.get(location.getCode());
            if (graph == null) {
                continue;
            }
            Set<String> keys = markers(location).keySet();
            assertThat(graph.spots().keySet())
                    .as("spots of %s", location.getCode())
                    .allSatisfy(key -> assertThat(keys).contains(key));
        }
    }

    private Map<String, Point> markers(Location location) {
        Map<String, Point> markers = new LinkedHashMap<>();
        location.getHotspots().forEach((direction, point) -> markers.put(direction.name(), Point.of(point)));
        location.getFeatures().forEach((feature, point) -> markers.put(feature.name(), Point.of(point)));
        npcs.findAll().stream()
                .filter(npc -> npc.getLocation().getCode().equals(location.getCode()))
                .forEach(npc -> markers.put(npc.getCode(), Point.of(npc.getPosition())));
        return markers;
    }
}
