import {setEncounter, showRunSummary} from "./combat.js";
import {DUNGEON_CELL, MAP_CELL, ROOMS, ROOM_STATES} from "./config.js";
import {$, api, el, guarded, lineTone, log, state, svg} from "./core.js";
import {closeDialogs} from "./drawer.js";
import {itemIcon} from "./fighters.js";
import {refreshGame, renderCharacter} from "./game.js";
import {renderLocation} from "./scene.js";

export function dungeonHere() {
    return state.dungeons.find((dungeon) => dungeon.entranceCode === state.character.location.code);
}

export function entranceIcon(dungeon) {
    return `assets/img/dungeons/${dungeon.code.toLowerCase()}_entrance.webp`;
}

export function renderEntrance() {
    const dungeon = dungeonHere();
    if (!dungeon || state.run) {
        closeDialogs("#entrance-dialog");
        return;
    }
    const tooLow = state.character.level < dungeon.requiredLevel;
    $("#entrance-icon").src = entranceIcon(dungeon);
    $("#entrance-name").textContent = dungeon.name;
    $("#entrance-desc").textContent = dungeon.description;
    $("#entrance-level").textContent = tooLow
        ? `Needs level ${dungeon.requiredLevel}. Much dark, very danger.`
        : `${dungeon.layers} layers, level ${dungeon.requiredLevel}+. Same seed, same tunnels.`;
    $("#entrance-level").classList.toggle("too-low", tooLow);
    $("#entrance-submit").disabled = tooLow || Boolean(state.encounter);
}

export function logDungeonHint() {
    const dungeon = dungeonHere();
    if (dungeon && !state.run) {
        log(`A dark passage here leads down to ${dungeon.name}.`, "system");
    }
}

export function dungeonBadges(locations, center, here) {
    const {width, height} = MAP_CELL;
    return locations.filter((location) => location.discovered).flatMap((location) => {
        const dungeon = state.dungeons.find((candidate) => candidate.entranceCode === location.code);
        if (!dungeon) {
            return [];
        }
        const {x, y} = center(location);
        const cx = x + width / 2 - 6;
        const cy = y - height / 2 + 2;
        const box = 32;
        const size = 26;
        const ready = location.code === here && !state.run && !state.encounter
            && state.character.level >= dungeon.requiredLevel;
        const classes = ["dungeon-badge"];
        if (ready) classes.push("ready");
        if (state.run && location.code === here) classes.push("active");
        const icon = svg("image", {
            href: entranceIcon(dungeon),
            x: cx - size / 2, y: cy - size / 2, width: size, height: size
        });
        icon.addEventListener("error", () => icon.replaceWith(svg("text", {x: cx, y: cy}, "⛏")));
        return [svg("g", {class: classes.join(" ")},
            svg("title", {}, `Entrance to ${dungeon.name} (level ${dungeon.requiredLevel}+)`),
            svg("rect", {x: cx - box / 2, y: cy - box / 2, width: box, height: box, rx: 7}),
            icon)];
    });
}

export function currentRoom(run) {
    return run.layers.flat().find((room) => room.id === run.currentRoom);
}

export function canLeaveWithBag(run) {
    const room = run.currentRoom ? currentRoom(run) : null;
    return run.outdated || !room || room.type === "REST";
}

export function renderDungeon() {
    const run = state.run;
    $("#dungeon").hidden = !run;
    if (!run) {
        return;
    }
    $("#dungeon-name").textContent = `⛏ ${run.name}`;
    $("#seed-text").textContent = run.seed;
    const items = run.bag.items.map((item) => {
        const icon = itemIcon(item, "small");
        icon.title = `${item.name} (${item.rarity})`;
        return icon;
    });
    $("#bag").replaceChildren(
        el("span", {className: "bag-label muted", textContent: "Bag"}),
        el("span", {className: "bag-gold", textContent: `${run.bag.gold} gold`}),
        ...(items.length ? items : [el("span", {className: "muted small", textContent: "no items yet"})]));
    const safe = canLeaveWithBag(run);
    const leave = $("#dungeon-leave");
    leave.textContent = safe ? "🏮 Leave with the bag" : "🏃 Flee (the bag stays behind)";
    leave.classList.toggle("danger", !safe);
    leave.title = safe ? "Walk back to the entrance and keep everything in the bag"
        : "Only rest rooms have a safe way out. Fleeing from here loses the bag.";
    leave.disabled = Boolean(state.encounter);
    drawDungeon($("#dungeon-map"), run);
}

export function renderCombatScene() {
    const type = fightRoomType();
    const combat = $("#combat");
    combat.classList.toggle("in-dungeon", Boolean(type));
    combat.classList.toggle("elite-fight", type === "ELITE");
    combat.classList.toggle("boss-fight", type === "BOSS");
}

export function drawDungeon(element, run) {
    const {width, row, radius, icon, padding} = DUNGEON_CELL;
    const layers = run.layers;
    const center = (room) => ({x: ((room.column + 0.5) * width) / layers[room.layer].length, y: padding + room.layer * row});
    const done = (room) => room.state === "CLEARED" || room.state === "CURRENT";

    const edges = layers.slice(0, -1).flatMap((layer, index) => layer.flatMap((room) => room.next.map((column) => {
        const target = layers[index + 1][column];
        const from = center(room);
        const to = center(target);
        const classes = ["edge"];
        if (room.state === "CURRENT" && target.state === "AVAILABLE") classes.push("open");
        else if (done(room) && done(target)) classes.push("walked");
        return svg("line", {x1: from.x, y1: from.y, x2: to.x, y2: to.y, class: classes.join(" ")});
    })));

    const nodes = layers.flat().map((room) => {
        const {x, y} = center(room);
        const info = ROOMS[room.type];
        const enterable = room.state === "AVAILABLE" && !state.encounter;
        const classes = ["room", room.state.toLowerCase()];
        if (!info) classes.push("unknown");
        if (room.type === "BOSS") classes.push("boss");
        if (enterable) classes.push("enterable");
        const node = svg("g", {class: classes.join(" ")},
            svg("title", {}, `${info ? info.name : "Unknown room"}: ${ROOM_STATES[room.state]}`),
            svg("circle", {cx: x, cy: y, r: radius}),
            info ? roomIcon(room.type, x, y, icon) : svg("text", {x, y}, "?"));
        if (enterable) {
            node.setAttribute("tabindex", "0");
            node.setAttribute("role", "button");
            node.addEventListener("click", () => enterRoom(room.id));
            node.addEventListener("keydown", (event) => {
                if (event.key === "Enter" || event.key === " ") {
                    event.preventDefault();
                    enterRoom(room.id);
                }
            });
        }
        return node;
    });

    element.setAttribute("viewBox", `0 0 ${width} ${padding * 2 + Math.max(0, layers.length - 1) * row}`);
    element.replaceChildren(...edges, ...nodes);
}

export function roomIcon(type, x, y, size) {
    const image = svg("image", {
        href: `assets/img/rooms/${type.toLowerCase()}.webp`,
        x: x - size / 2, y: y - size / 2, width: size, height: size
    });
    image.addEventListener("error", () => image.replaceWith(svg("text", {x, y}, ROOMS[type].icon)));
    return image;
}

export function fightRoomType() {
    if (!state.run || !state.encounter || !state.run.currentRoom) {
        return null;
    }
    const room = currentRoom(state.run);
    return room ? room.type : null;
}

export async function startDungeon(event) {
    event.preventDefault();
    const dungeon = dungeonHere();
    if (!dungeon || state.run || state.encounter) {
        return;
    }
    const seedText = $("#entrance-seed").value.trim();
    const body = seedText ? {dungeon: dungeon.code, seed: Number(seedText)} : {dungeon: dungeon.code};
    await guarded(async () => {
        state.run = await api("POST", `/characters/${state.character.id}/dungeon`, body);
        $("#entrance-seed").value = "";
        closeDialogs("#entrance-dialog");
        log(`${state.character.name} climbs down into ${state.run.name}. Seed ${state.run.seed}. Same seed, same tunnels.`, "system turn");
        renderLocation();
        renderDungeon();
    });
}

export async function enterRoom(roomId) {
    if (!state.run || state.encounter) {
        return;
    }
    await guarded(async () => {
        const result = await api("POST", `/characters/${state.character.id}/dungeon/rooms/${roomId}`);
        result.log.forEach((line, index) => log(line, index === 0 ? `${lineTone(line)} turn` : lineTone(line)));
        state.run = result.run;
        Object.assign(state.character, {hp: result.hp, maxHp: result.maxHp});
        renderCharacter();
        setEncounter(result.encounter);
    });
}

export async function leaveDungeon() {
    const run = state.run;
    if (!run || state.encounter) {
        return;
    }
    const losing = !canLeaveWithBag(run) && (run.bag.gold > 0 || run.bag.items.length > 0);
    const count = run.bag.items.length;
    if (losing && !window.confirm(`Flee now and leave ${run.bag.gold} gold and ${count} ${count === 1 ? "item" : "items"} behind?`)) {
        return;
    }
    await guarded(async () => {
        const result = await api("POST", `/characters/${state.character.id}/dungeon/abandon`);
        result.log.forEach((line, index) => log(line, index === 0 ? `${lineTone(line)} turn` : lineTone(line)));
        state.run = null;
        await refreshGame();
        showRunSummary(run, canLeaveWithBag(run) ? "LEFT" : "FLED", result.log);
    });
}

export async function copySeed() {
    if (!state.run) {
        return;
    }
    const seed = String(state.run.seed);
    try {
        await navigator.clipboard.writeText(seed);
        $("#seed-text").textContent = "copied!";
        setTimeout(() => {
            if (state.run) {
                $("#seed-text").textContent = state.run.seed;
            }
        }, 1200);
    } catch {
        log(`Seed of this dungeon: ${seed}`, "system");
    }
}
