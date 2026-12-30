import {replay} from "./combat.js";
import {EXIT_SPOTS, FLOW_LAYOUT, ROOMS, STAGE_SPOTS, VERTICAL} from "./config.js";
import {$, el, log, state} from "./core.js";
import {talkTo} from "./dialogue.js";
import {focusEntrance, focusPanel} from "./drawer.js";
import {currentRoom, dungeonHere, renderEntrance} from "./dungeon.js";
import {preload} from "./fx.js";
import {renderMap} from "./map.js";
import {showPanel} from "./shops.js";
import {WALKER_HEIGHT, approach, arrivalSpot, drawScenePaths, goThrough, homeSpot, placeWalker, standSpot, walker} from "./walker.js";

export function renderLocation() {
    const location = state.character.location;
    $("#loc-name").textContent = state.run ? state.run.name : location.name;
    const room = state.run && state.run.currentRoom ? currentRoom(state.run) : null;
    $("#place-note").hidden = !state.run;
    $("#place-note").textContent = !state.run ? ""
        : room ? `Layer ${room.layer + 1}/${state.run.layers.length} · ${ROOMS[room.type]?.icon || "❔"} ${ROOMS[room.type]?.name || "Unknown room"}`
            : "At the entrance · pick a tunnel";
    $("#minimap").toggleAttribute("hidden", Boolean(state.run));
    $("#loc-desc").textContent = location.description;
    renderScene();
    renderEntrance();
    $("#shop-tab").hidden = !location.shop;
    $("#workbench-tab").hidden = !location.workbench;
    $("#healer-tab").hidden = !location.healPricePerHp;
    if ((!location.shop && !$("#shop").hidden) || (!location.workbench && !$("#workbench").hidden)
        || (!location.healPricePerHp && !$("#healer").hidden)) {
        showPanel("inventory");
    }
    renderMap();
}

export function renderScene() {
    const location = state.character.location;
    const game = $("#game");
    const image = new URL(`assets/img/locations/${location.code.toLowerCase()}.webp`, document.baseURI);
    game.style.setProperty("--scene-image", `url("${image.href}")`);
    game.style.setProperty("--scene-hue", sceneHue(location.code));
    applyStageSpots(state.run ? state.run.dungeon : location.code);
    if (state.run) {
        const dungeon = new URL(`assets/img/dungeons/${state.run.dungeon.toLowerCase()}_scene.webp`, document.baseURI);
        game.style.setProperty("--dungeon-image", `url("${dungeon.href}")`);
    } else {
        game.style.removeProperty("--dungeon-image");
    }
    const blocked = Boolean(state.encounter || state.run);
    $("#scene").classList.toggle("fighting", Boolean(state.encounter));
    $("#stage").hidden = !state.encounter;
    $("#scene").classList.toggle("blocked", blocked);
    $("#scene").classList.toggle("in-run", Boolean(state.run));
    if (state.sceneCode && state.sceneCode !== location.code) {
        replay($("#scene"), "entering");
    }
    if (state.sceneCode !== location.code) {
        placeWalker(state.sceneCode ? arrivalSpot(location) : homeSpot());
        drawScenePaths();
    }
    state.sceneCode = location.code;
    preload(location.exits.filter((exit) => exit.discovered).map((exit) => `locations/${exit.target.toLowerCase()}`));
    $("#scene-exits").replaceChildren(
        ...location.features.map((feature) => featureSpot(feature, blocked, location)).filter(Boolean),
        ...location.npcs.map((npc) => npcSpot(npc, blocked)),
        ...location.exits.map((exit) => exitHotspot(exit, blocked)));
}

export function placeSpot(button, {x, y}) {
    button.style.left = `clamp(var(--safe-left, 0%), ${x}%, var(--safe-right, 100%))`;
    button.style.top = `clamp(var(--safe-top, 0%), ${y}%, var(--safe-bottom, 100%))`;
}

export const SCENE_WIDTH = 1280;
export const SHARPNESS = new ResizeObserver((entries) => entries.forEach((entry) => fitRendering(entry.target)));

export function fitRendering(image) {
    if (!image.isConnected) {
        SHARPNESS.unobserve(image);
        return;
    }
    image.classList.toggle("enlarged", image.naturalWidth > 0 && image.clientWidth > image.naturalWidth);
}

export function watchRendering(image) {
    if (image instanceof HTMLImageElement) {
        fitRendering(image);
        SHARPNESS.observe(image);
    }
}

export function updateSafeArea() {
    const frame = $(".frame").getBoundingClientRect();
    const view = $(".viewport").getBoundingClientRect();
    if (!frame.width || !frame.height) {
        return;
    }
    const cropX = Math.max(0, (frame.width - view.width) / 2) / frame.width * 100;
    const cropY = Math.max(0, (frame.height - view.height) / 2) / frame.height * 100;
    const narrow = window.matchMedia(FLOW_LAYOUT).matches;
    const scale = narrow ? 1 : Math.min(1.6, Math.max(0.6, (window.innerHeight - 60) / 820));
    $("#game").style.setProperty("--ui-scale", scale.toFixed(3));
    const scene = $("#scene");
    scene.classList.toggle("enlarged", frame.width > SCENE_WIDTH);
    scene.style.setProperty("--stage-floor", `${(100 - cropY - 2).toFixed(2)}%`);
    state.view = {left: cropX + 5, right: 100 - cropX - 5, floor: 100 - cropY - 2};
    $("#walker").style.setProperty("--walker-size", `${Math.max(56, Math.round(frame.height * WALKER_HEIGHT))}px`);
    if (!walker.animation) {
        placeWalker(walker);
    }
    scene.style.setProperty("--safe-left", `${(cropX + 5).toFixed(2)}%`);
    scene.style.setProperty("--safe-right", `${(100 - cropX - 5).toFixed(2)}%`);
    scene.style.setProperty("--safe-top", `${(cropY + 6).toFixed(2)}%`);
    scene.style.setProperty("--safe-bottom", `${(100 - cropY - 8).toFixed(2)}%`);
    const dock = $(".dock").getBoundingClientRect();
    $(".viewport").style.setProperty("--dock-h", `${Math.round(dock.height)}px`);
    $(".viewport").style.setProperty("--dock-w", `${Math.round(dock.width)}px`);
}

export function featureSpot(feature, blocked, location) {
    const dungeon = dungeonHere();
    const kinds = {
        SHOP: {icon: "🏪", label: location.shopkeeper || "Shopkeeper", title: `Browse ${location.shopkeeper || "the shopkeeper"}'s wares`, open: () => focusPanel("shop")},
        WORKBENCH: {icon: "🔨", label: "Workbench", title: "Craft at the workbench", open: () => focusPanel("workbench")},
        DUNGEON: {icon: "⛏", label: dungeon ? dungeon.name : "Dungeon", title: dungeon ? `Enter ${dungeon.name}` : "Enter the dungeon", open: focusEntrance},
        HEALER: {icon: "🍵", label: "Monk", title: "Ask the monk for healing tea", open: () => focusPanel("healer")}
    };
    const kind = kinds[feature.feature];
    if (!kind) {
        return null;
    }
    const button = el("button", {
            type: "button",
            className: `feature feature-${feature.feature.toLowerCase()}`,
            title: kind.title,
            disabled: blocked
        },
        el("span", {className: "feature-icon", textContent: kind.icon, ariaHidden: "true"}),
        el("span", {className: "feature-name", textContent: kind.label}));
    button.setAttribute("aria-label", `${kind.label}: ${kind.title}`);
    placeSpot(button, feature.position);
    button.addEventListener("click", () => approach(standSpot(feature.feature, feature.position), kind.open));
    return button;
}

export const QUEST_MARKERS = {
    OFFER: {symbol: "!", label: "has a quest for you"},
    TURN_IN: {symbol: "?", label: "is waiting for your report"}
};

export function npcSpot(npc, blocked) {
    const marker = QUEST_MARKERS[npc.questMarker];
    const button = el("button", {
            type: "button",
            className: "feature feature-npc",
            title: `Talk to ${npc.name}`,
            disabled: blocked,
            onclick: () => approach(standSpot(npc.code, npc.position), () => talkTo(npc.code))
        },
        marker ? el("span", {className: `quest-marker ${npc.questMarker}`, textContent: marker.symbol, ariaHidden: "true"}) : null,
        el("span", {className: "feature-icon", textContent: "💬", ariaHidden: "true"}),
        el("span", {className: "feature-name", textContent: npc.name}));
    button.setAttribute("aria-label", marker ? `Talk to ${npc.name}, who ${marker.label}` : `Talk to ${npc.name}`);
    placeSpot(button, npc.position);
    return button;
}

export function sceneHue(code) {
    let hash = 0;
    for (const char of code) {
        hash = (hash * 31 + char.charCodeAt(0)) % 360;
    }
    return String(hash);
}

export function exitHotspot(exit, blocked) {
    const spot = EXIT_SPOTS[exit.direction];
    const {x, y} = exit.position || spot;
    const locked = exit.requirements.length > 0;
    const classes = ["exit", `exit-${exit.direction.toLowerCase()}`];
    if (locked) classes.push("locked");
    if (!exit.discovered) classes.push("unknown");
    const destination = exit.discovered ? exit.name : "somewhere unexplored";
    const title = locked
        ? `${destination} is closed. Requires ${exit.requirements.join(", ")}.`
        : `${VERTICAL.has(exit.direction) ? "Go" : "Walk"} ${exit.direction.toLowerCase()} to ${destination} (${spot.key})`;
    const button = el("button", {type: "button", className: classes.join(" "), title, disabled: blocked},
        el("span", {className: "exit-arrow", textContent: spot.arrow}),
        el("span", {className: "exit-name", textContent: exit.name}),
        locked ? el("span", {className: "exit-lock", textContent: "🔒"}) : null);
    button.setAttribute("aria-label", title);
    placeSpot(button, {x, y});
    button.addEventListener("click", () => goThrough(exit.direction));
    return button;
}

export function applyStageSpots(code) {
    const spots = {...STAGE_SPOTS.DEFAULT, ...STAGE_SPOTS[code]};
    const scene = $("#scene");
    scene.style.setProperty("--hero-x", `${spots.hero.x}%`);
    scene.style.setProperty("--hero-y", `${spots.hero.y}%`);
    scene.style.setProperty("--foes-x", `${spots.foes.x}%`);
    scene.style.setProperty("--foes-y", `${spots.foes.y}%`);
}

export function pickScenePoint(event) {
    const stagePick = event.shiftKey || event.altKey;
    if (!stagePick && event.target !== event.currentTarget && event.target.id !== "scene-exits") {
        return;
    }
    const box = event.currentTarget.getBoundingClientRect();
    const x = Math.round(((event.clientX - box.left) / box.width) * 100);
    const y = Math.round(((event.clientY - box.top) / box.height) * 100);
    if (stagePick) {
        event.preventDefault();
        event.stopPropagation();
        const side = event.shiftKey ? "hero" : "foes";
        $("#scene").style.setProperty(`--${side}-x`, `${x}%`);
        $("#scene").style.setProperty(`--${side}-y`, `${y}%`);
        const code = state.run ? state.run.dungeon : state.character.location.code;
        log(`Stage spot ${code} ${side}: {x: ${x}, y: ${y}}`, "system");
        navigator.clipboard?.writeText(`${side}: {x: ${x}, y: ${y}}`).catch(() => {});
        return;
    }
    const row = `('${state.character.location.code}', '?', ${x}, ${y})`;
    log(`Scene point ${row}`, "system");
    navigator.clipboard?.writeText(row).catch(() => {});
}
