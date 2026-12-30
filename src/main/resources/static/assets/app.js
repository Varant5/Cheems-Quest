import {openAttributes, renderAttributes, resetAttributes, toggleAttributes, trainAttributes} from "./js/attributes.js";
import {createCharacter, logout, openCharacters, setAuthMode, showCharactersError, startSession, submitAuth} from "./js/auth.js";
import {act} from "./js/combat.js";
import {CHARACTER_KEY, FIRST_ITEM_KEY, KEY_DIRECTIONS, SCENE_DEBUG, TOKEN_KEY} from "./js/config.js";
import {$, guarded, state, storage} from "./js/core.js";
import {closeDialogs, closeDrawer, toggleDrawer, toggleLog} from "./js/drawer.js";
import {copySeed, leaveDungeon, startDungeon} from "./js/dungeon.js";
import {enterGame} from "./js/game.js";
import {openFullMap} from "./js/map.js";
import {pickScenePoint, updateSafeArea, watchRendering} from "./js/scene.js";
import {showPanel} from "./js/shops.js";
import {learnedSkills} from "./js/skills.js";
import {openTree, resetTree, toggleTree} from "./js/tree.js";
import {goThrough, walkOnScene} from "./js/walker.js";

function onKey(event) {
    if ($("#game").hidden || event.ctrlKey || event.metaKey || event.altKey || event.target.matches("input")) {
        return;
    }
    const direction = KEY_DIRECTIONS[event.key];
    const digit = /^[1-9]$/.test(event.key) ? Number(event.key) : null;
    const skill = digit && digit < FIRST_ITEM_KEY ? learnedSkills()[digit - 1] : null;
    if ($("#entrance-dialog").open || $("#run-dialog").open) {
        return;
    }
    if ($("#talk-dialog").open) {
        const answer = digit && !$("#talk-choices").hidden && $("#talk-choices").children[digit - 1];
        if (state.typing && (event.key === " " || event.key === "Enter")) {
            event.preventDefault();
            $("#talk-line").click();
        } else if (answer) {
            event.preventDefault();
            answer.querySelector("button").click();
        }
        return;
    }
    if (event.key === "k" || event.key === "K") {
        event.preventDefault();
        closeDialogs("#map-dialog", "#attr-dialog");
        toggleTree();
    } else if (event.key === "c" || event.key === "C") {
        event.preventDefault();
        closeDialogs("#map-dialog", "#tree-dialog");
        toggleAttributes();
    } else if ($("#tree-dialog").open || $("#attr-dialog").open) {
        return;
    } else if (event.key === "Escape" && $("#map-dialog").open) {
        return;
    } else if (event.key === "Escape" && !$("#drawer").hidden) {
        event.preventDefault();
        closeDrawer();
    } else if (event.key === "Escape" && $("#log-panel").classList.contains("open")) {
        event.preventDefault();
        toggleLog(false);
    } else if (event.key === "i" || event.key === "I") {
        event.preventDefault();
        toggleDrawer("inventory");
    } else if (event.key === "j" || event.key === "J") {
        event.preventDefault();
        toggleDrawer("quests");
    } else if (event.key === "l" || event.key === "L") {
        event.preventDefault();
        toggleLog();
    } else if (event.key === "m" || event.key === "M") {
        event.preventDefault();
        if ($("#map-dialog").open) {
            $("#map-dialog").close();
        } else if (!state.encounter) {
            openFullMap();
        }
    } else if (direction) {
        event.preventDefault();
        goThrough(direction);
    } else if (skill) {
        event.preventDefault();
        act(skill.code);
    } else if (state.encounter && digit && digit >= FIRST_ITEM_KEY) {
        const button = $("#combat-items").children[digit - FIRST_ITEM_KEY];
        if (button) {
            event.preventDefault();
            if (!button.disabled) {
                button.click();
            }
        }
    }
}

async function init() {
    for (const tab of document.querySelectorAll("#auth .tab")) {
        tab.addEventListener("click", () => setAuthMode(tab.dataset.mode));
    }
    for (const tab of document.querySelectorAll("#game .tab")) {
        tab.addEventListener("click", () => showPanel(tab.dataset.panel));
    }
    $("#full-map-button").addEventListener("click", openFullMap);
    $("#minimap").addEventListener("click", () => !state.encounter && openFullMap());
    $("#minimap").addEventListener("keydown", (event) => {
        if ((event.key === "Enter" || event.key === " ") && !state.encounter) {
            event.preventDefault();
            openFullMap();
        }
    });
    for (const button of document.querySelectorAll(".quick-action[data-panel]")) {
        button.addEventListener("click", () => toggleDrawer(button.dataset.panel));
    }
    $("#drawer-close").addEventListener("click", closeDrawer);
    $("#drawer-backdrop").addEventListener("click", closeDrawer);
    const safeArea = new ResizeObserver(updateSafeArea);
    safeArea.observe($(".viewport"));
    safeArea.observe($(".dock"));
    safeArea.observe($(".frame"));
    $("#scene").addEventListener("load", (event) => watchRendering(event.target), true);
    if (!SCENE_DEBUG) {
        $("#scene").addEventListener("click", walkOnScene);
    }
    document.querySelectorAll("#scene img").forEach(watchRendering);
    $("#log-toggle").addEventListener("click", () => toggleLog());
    if (SCENE_DEBUG) {
        $("#scene").classList.add("debug");
        $("#scene").addEventListener("click", pickScenePoint);
    }
    $("#entrance-form").addEventListener("submit", startDungeon);
    $("#entrance-close").addEventListener("click", () => $("#entrance-dialog").close());
    $("#run-close").addEventListener("click", () => $("#run-dialog").close());
    $("#run-done").addEventListener("click", () => $("#run-dialog").close());
    $("#entrance-dialog").addEventListener("click", (event) => {
        if (event.target === event.currentTarget) {
            event.currentTarget.close();
        }
    });
    $("#dungeon-leave").addEventListener("click", leaveDungeon);
    $("#dungeon-seed").addEventListener("click", copySeed);
    $("#map-dialog-close").addEventListener("click", () => $("#map-dialog").close());
    $("#talk-close").addEventListener("click", () => $("#talk-dialog").close());
    $("#talk-dialog").addEventListener("close", () => {
        clearInterval(state.typing);
        state.typing = null;
    });
    $("#map-dialog").addEventListener("click", (event) => {
        if (event.target === event.currentTarget) {
            event.currentTarget.close();
        }
    });
    $("#tree-button").addEventListener("click", openTree);
    $("#tree-reset").addEventListener("click", resetTree);
    $("#tree-dialog-close").addEventListener("click", () => $("#tree-dialog").close());
    $("#tree-dialog").addEventListener("click", (event) => {
        if (event.target === event.currentTarget) {
            event.currentTarget.close();
        }
    });
    $("#attr-button").addEventListener("click", openAttributes);
    $("#attr-reset").addEventListener("click", resetAttributes);
    $("#attr-train").addEventListener("click", trainAttributes);
    $("#attr-clear").addEventListener("click", () => {
        state.pendingPoints = {};
        renderAttributes();
    });
    $("#attr-dialog-close").addEventListener("click", () => $("#attr-dialog").close());
    $("#attr-dialog").addEventListener("close", () => {
        state.pendingPoints = {};
    });
    $("#attr-dialog").addEventListener("click", (event) => {
        if (event.target === event.currentTarget) {
            event.currentTarget.close();
        }
    });
    $("#auth-form").addEventListener("submit", submitAuth);
    $("#create-form").addEventListener("submit", createCharacter);
    $("#logout").addEventListener("click", () => logout());
    $("#to-characters").addEventListener("click", () => guarded(openCharacters, showCharactersError));
    document.addEventListener("keydown", onKey);

    const token = storage.get(TOKEN_KEY);
    if (!token || !startSession(token)) {
        logout();
        return;
    }
    const characterId = storage.get(CHARACTER_KEY);
    await guarded(async () => {
        if (characterId) {
            try {
                await enterGame(characterId);
                return;
            } catch (error) {
                if (error.status === 401) {
                    throw error;
                }
            }
        }
        await openCharacters();
    }, showCharactersError);
}

init();
