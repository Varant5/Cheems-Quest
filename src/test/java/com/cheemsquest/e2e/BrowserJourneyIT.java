package com.cheemsquest.e2e;

import com.cheemsquest.TestRandomConfiguration;
import com.cheemsquest.TestRandomConfiguration.SettableRandom;
import com.cheemsquest.TestcontainersConfiguration;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.LocationRepository;
import com.cheemsquest.persistence.PlayerRepository;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import({TestcontainersConfiguration.class, TestRandomConfiguration.class})
class BrowserJourneyIT {

    private static final Path ARTIFACTS = Path.of("target", "e2e");
    private static final Pattern EXPECTED_MISSING = Pattern.compile(".*/api/characters/[^/]+/(encounter|dungeon)$");
    private static final int LEVEL_NINE_EXPERIENCE = 1800;
    private static final String ROUND_OVER =
            "() => { const combat = document.querySelector('#combat'); return combat.hidden || !combat.classList.contains('animating'); }";

    private static Playwright playwright;
    private static Browser browser;

    @LocalServerPort
    private int port;

    @Autowired
    private SettableRandom random;

    @Autowired
    private PlayerRepository players;

    @Autowired
    private GameCharacterRepository characters;

    @Autowired
    private LocationRepository locations;

    @Autowired
    private TransactionTemplate transaction;

    private BrowserContext context;
    private Page page;
    private final List<String> problems = new CopyOnWriteArrayList<>();
    private boolean passed;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions();
        String channel = System.getProperty("e2e.channel", "");
        if (!channel.isBlank()) {
            options.setChannel(channel);
        }
        browser = playwright.chromium().launch(options);
    }

    @AfterAll
    static void closeBrowser() {
        playwright.close();
    }

    @BeforeEach
    void openPage() {
        random.reset();
        context = browser.newContext(new Browser.NewContextOptions().setViewportSize(1600, 900));
        context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
        page = context.newPage();
        page.onPageError(error -> problems.add("page error: " + error));
        page.onResponse(response -> {
            boolean expected = response.status() == 404 && EXPECTED_MISSING.matcher(response.url()).matches();
            if (response.status() >= 400 && !expected) {
                problems.add(response.status() + " " + response.request().method() + " " + response.url());
            }
        });
        page.navigate("http://localhost:" + port + "/");
    }

    @AfterEach
    void closePage(TestInfo info) {
        String name = info.getTestMethod().map(method -> method.getName()).orElse("journey");
        if (passed) {
            context.tracing().stop();
        } else {
            page.screenshot(new Page.ScreenshotOptions().setPath(ARTIFACTS.resolve(name + ".png")));
            context.tracing().stop(new Tracing.StopOptions().setPath(ARTIFACTS.resolve(name + "-trace.zip")));
        }
        context.close();
        random.reset();
    }

    @Test
    void newPlayerLooksAroundTheDoghouse() {
        UUID character = startAsNewWarrior();
        update(character, hero -> hero.gainExperience(LEVEL_NINE_EXPERIENCE));
        reloadGame();

        BoundingBox before = page.locator("#walker").boundingBox();
        page.mouse().click(1100, 820);
        page.waitForTimeout(2500);
        BoundingBox after = page.locator("#walker").boundingBox();
        assertThat(Math.hypot(after.x - before.x, after.y - before.y)).as("the hero walks").isGreaterThan(50);

        for (String key : List.of("i", "j")) {
            page.keyboard().press(key);
            assertThat(page.locator("#drawer")).isVisible();
            page.keyboard().press("Escape");
            assertThat(page.locator("#drawer")).isHidden();
        }
        toggleDialog("k", "#tree-dialog");
        assertThat(page.locator("#tree-dialog .talent").first()).isVisible();
        toggleDialog("k", "#tree-dialog");
        toggleDialog("c", "#attr-dialog");
        toggleDialog("c", "#attr-dialog");
        toggleDialog("m", "#map-dialog");
        toggleDialog("m", "#map-dialog");

        page.click(".feature-shop");
        assertThat(page.locator("#drawer")).isVisible();
        page.keyboard().press("Escape");

        page.click(".feature-npc");
        assertThat(page.locator("#talk-dialog")).isVisible();
        page.keyboard().press("Escape");

        finish();
    }

    @Test
    void warriorWinsAFightOnTheWayNorth() {
        UUID character = startAsNewWarrior();
        update(character, hero -> hero.gainExperience(LEVEL_NINE_EXPERIENCE));
        reloadGame();

        random.set(0.0);
        page.keyboard().press("w");
        assertThat(page.locator("#combat")).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(15000));
        random.reset();
        assertThat(page.locator("#loc-name")).hasText("Wow Forest");

        for (int turn = 0; turn < 20 && page.locator("#combat").isVisible(); turn++) {
            page.locator("#skills .skill:not([disabled])").first().click();
            page.waitForTimeout(300);
            page.waitForFunction(ROUND_OVER);
        }
        assertThat(page.locator("#combat")).isHidden();
        assertThat(page.locator("#log")).containsText("VICTORY");
        assertThat(page.locator("#walker")).isVisible();

        finish();
    }

    @Test
    void heroClimbsIntoTheBonkMines() {
        UUID character = startAsNewWarrior();
        update(character, hero -> {
            hero.gainExperience(LEVEL_NINE_EXPERIENCE);
            hero.moveTo(locations.getReferenceById("ECHO_CAVE"));
        });
        reloadGame();

        page.click(".feature-dungeon");
        assertThat(page.locator("#entrance-dialog")).isVisible();
        page.click("#entrance-submit");
        assertThat(page.locator("#place-note")).containsText("At the entrance");

        random.reset();
        page.locator(".room.enterable").first().click();
        assertThat(page.locator("#place-note")).containsText("Layer 1/");

        finish();
    }

    private UUID startAsNewWarrior() {
        String name = "e2e" + UUID.randomUUID().toString().substring(0, 8);
        page.click(".tab[data-mode=\"register\"]");
        page.fill("#auth-form input[name=\"username\"]", name);
        page.fill("#auth-form input[name=\"password\"]", "much-secret-very-safe");
        page.click("#auth-submit");
        assertThat(page.locator("#characters")).isVisible();
        page.locator("#class-picker input[name=characterClass]:checked")
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        page.waitForTimeout(300);
        page.click("#create-form button[type=submit]");
        assertThat(page.locator("#game")).isVisible();
        page.locator("#walker").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        UUID player = players.findByUsername(name).orElseThrow().getId();
        return characters.findByPlayerIdOrderByCreatedAt(player).getFirst().getId();
    }

    private void update(UUID character, Consumer<GameCharacter> change) {
        transaction.executeWithoutResult(status -> change.accept(characters.findById(character).orElseThrow()));
    }

    private void reloadGame() {
        page.reload();
        assertThat(page.locator("#game")).isVisible();
        page.locator("#walker").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        page.waitForTimeout(500);
    }

    private void toggleDialog(String key, String dialog) {
        boolean open = page.locator(dialog).isVisible();
        page.keyboard().press(key);
        if (open) {
            assertThat(page.locator(dialog)).isHidden();
        } else {
            assertThat(page.locator(dialog)).isVisible();
        }
    }

    private void finish() {
        assertThat(problems).as("browser errors and failed requests").isEmpty();
        passed = true;
    }
}
