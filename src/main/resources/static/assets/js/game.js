import {renderAttributes} from "./attributes.js";
import {fetchRun, loadClasses} from "./auth.js";
import {enemyNames, setEncounter} from "./combat.js";
import {CHARACTER_KEY} from "./config.js";
import {$, api, log, show, state, storage} from "./core.js";
import {toggleLog} from "./drawer.js";
import {logDungeonHint, renderDungeon} from "./dungeon.js";
import {renderHeroAvatar} from "./fighters.js";
import {preloadBattleArt} from "./fx.js";
import {renderInventory} from "./inventory.js";
import {renderQuests} from "./quests.js";
import {renderLocation} from "./scene.js";
import {renderHealer} from "./shops.js";
import {renderSkills} from "./skills.js";
import {renderTree} from "./tree.js";

export async function enterGame(id) {
    const [character, inventory, quests, encounter, map, skillTree, attributes, dungeons, run] = await Promise.all([
        api("GET", `/characters/${id}`),
        api("GET", `/characters/${id}/inventory`),
        api("GET", `/characters/${id}/quests`),
        api("GET", `/characters/${id}/encounter`).catch((error) => {
            if (error.status === 404) {
                return null;
            }
            throw error;
        }),
        api("GET", `/characters/${id}/map`),
        api("GET", `/characters/${id}/skill-tree`),
        api("GET", `/characters/${id}/attributes`),
        api("GET", "/dungeons"),
        fetchRun(id),
        loadClasses()
    ]);
    storage.set(CHARACTER_KEY, id);
    preloadBattleArt();
    state.map = map;
    state.character = character;
    state.selectedItem = null;
    state.inventoryFilter = "all";
    state.questFilter = "active";
    state.questFilterPicked = false;
    $("#drawer").hidden = true;
    $("#drawer-backdrop").hidden = true;
    toggleLog(false);
    state.skillTree = skillTree;
    state.dungeons = dungeons;
    state.attributes = attributes;
    state.pendingPoints = {};
    state.run = run;
    renderSkills();
    $("#log").replaceChildren();
    show("game");
    renderCharacter();
    renderLocation();
    log(`${character.name} is in ${character.location.name}.`, "system turn");
    log(character.location.description, "muted");
    if (run) {
        log(`${character.name} is deep in ${run.name} (seed ${run.seed}).`, "system");
    } else {
        logDungeonHint();
    }
    setEncounter(encounter);
    if (encounter) {
        log(`The fight is still on! ${enemyNames(encounter)} won't let you go.`, "bad");
    }
    renderInventory(inventory);
    renderQuests(quests);
}

export async function refreshGame() {
    const id = state.character.id;
    const [character, inventory, quests, map, skillTree, attributes, run] = await Promise.all([
        api("GET", `/characters/${id}`),
        api("GET", `/characters/${id}/inventory`),
        api("GET", `/characters/${id}/quests`),
        api("GET", `/characters/${id}/map`),
        api("GET", `/characters/${id}/skill-tree`),
        api("GET", `/characters/${id}/attributes`),
        fetchRun(id)
    ]);
    state.character = character;
    state.map = map;
    state.skillTree = skillTree;
    state.attributes = attributes;
    state.run = run;
    renderSkills();
    renderTree();
    renderAttributes();
    renderCharacter();
    renderLocation();
    renderDungeon();
    renderInventory(inventory);
    renderQuests(quests);
}

export function experienceForLevel(level) {
    return 25 * level * (level - 1);
}

export function setBar(selector, value, max) {
    const percent = max > 0 ? Math.max(0, Math.min(100, (value / max) * 100)) : 0;
    $(selector).style.width = `${percent}%`;
}

export function renderCharacter() {
    const c = state.character;
    $("#char-name").textContent = c.name;
    $("#char-level").textContent = `Level ${c.level}`;
    $("#hp-text").textContent = `${c.hp} / ${c.maxHp}`;
    setBar("#hp-bar", c.hp, c.maxHp);
    const floor = experienceForLevel(c.level);
    $("#exp-text").textContent = `${c.experience} / ${c.experienceForNextLevel}`;
    setBar("#exp-bar", c.experience - floor, c.experienceForNextLevel - floor);
    $("#atk").textContent = c.stats.physicalAttack;
    $("#def").textContent = c.stats.physicalDefense;
    $("#gold").textContent = c.gold;
    $("#skill-points").textContent = c.skillPoints;
    $("#skill-points").hidden = !c.skillPoints;
    $("#tree-button").classList.toggle("has-points", c.skillPoints > 0);
    $("#attr-points-badge").textContent = c.stats.attributePoints;
    $("#attr-points-badge").hidden = !c.stats.attributePoints;
    $("#attr-button").classList.toggle("has-points", c.stats.attributePoints > 0);
    renderHeroAvatar();
    if (!$("#healer").hidden) {
        renderHealer();
    }
}
