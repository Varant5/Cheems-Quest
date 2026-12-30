import {EXIT_SPOTS, MAP_CELL} from "./config.js";
import {$, el, state, svg} from "./core.js";
import {dungeonBadges} from "./dungeon.js";
import {goThrough} from "./walker.js";
import {travelTo} from "./world.js";

export function mapLabel(name) {
    const words = name.split(" ");
    if (name.length <= 12 || words.length < 2) {
        return [name];
    }
    let best = 1;
    for (let i = 1; i < words.length; i++) {
        const diff = (a) => Math.abs(words.slice(0, a).join(" ").length - words.slice(a).join(" ").length);
        if (diff(i) < diff(best)) {
            best = i;
        }
    }
    return [words.slice(0, best).join(" "), words.slice(best).join(" ")];
}

export function floorName(floor) {
    return floor === 0 ? "Ground" : floor > 0 ? `Floor +${floor}` : `Floor −${-floor}`;
}

export function renderMap() {
    const map = state.map;
    if (!map || !state.character) {
        return;
    }
    const spot = map.locations.find((location) => location.code === state.character.location.code);
    if (spot) {
        drawMap($("#minimap"), {x: spot.x - 1, y: spot.y - 1, cols: 3, rows: 3, floor: spot.floor, mini: true});
        $("#minimap-floor").textContent = spot.floor === 0 ? "" : floorName(spot.floor);
        $("#minimap-floor").hidden = spot.floor === 0;
    }
    const dialog = $("#map-dialog");
    if (dialog.open && state.encounter) {
        dialog.close();
    } else if (dialog.open) {
        const floors = [...new Set(map.locations.filter((location) => location.discovered)
            .map((location) => location.floor))].sort((a, b) => b - a);
        const floor = floors.includes(state.mapFloor) ? state.mapFloor : spot ? spot.floor : 0;
        const onFloor = map.locations.filter((location) => location.floor === floor);
        const xs = onFloor.map((location) => location.x);
        const ys = onFloor.map((location) => location.y);
        const cols = Math.max(5, Math.max(...xs) - Math.min(...xs) + 1);
        const rows = Math.max(4, Math.max(...ys) - Math.min(...ys) + 1);
        const x = Math.floor((Math.min(...xs) + Math.max(...xs) + 1 - cols) / 2);
        const y = Math.floor((Math.min(...ys) + Math.max(...ys) + 1 - rows) / 2);
        $("#map-title").textContent = floor === 0 ? "World map" : `World map · ${floorName(floor)}`;
        $("#map-floors").hidden = floors.length < 2;
        $("#map-floors").replaceChildren(...floors.map((level) => el("button", {
                type: "button",
                className: `chip${level === floor ? " active" : ""}`,
                ariaPressed: String(level === floor),
                title: spot && level === spot.floor ? "The floor Cheems stands on" : `Look at ${floorName(level).toLowerCase()}`,
                onclick: () => showMapFloor(level)
            },
            `${level > 0 ? "▲ " : level < 0 ? "▼ " : ""}${floorName(level)}`,
            spot && level === spot.floor ? el("span", {className: "chip-count", textContent: " · you"}) : null)));
        drawMap($("#full-map"), {x, y, cols, rows, floor});
    }
}

export function showMapFloor(floor) {
    if (!state.map.locations.some((location) => location.floor === floor && location.discovered)) {
        return;
    }
    state.mapFloor = floor;
    renderMap();
}

export function openFullMap() {
    if (!state.map) {
        return;
    }
    state.mapFloor = null;
    $("#map-dialog").showModal();
    renderMap();
}

export function drawMap(element, view) {
    const map = state.map;
    const {width, height, gapX, gapY, padding} = MAP_CELL;
    const here = state.character.location.code;
    const current = map.locations.find((location) => location.code === here);
    const walkable = new Map(state.encounter || !current
        ? []
        : Object.entries(current.exits).map(([direction, code]) => [code, direction]));
    const byCode = new Map(map.locations.map((location) => [location.code, location]));
    const visible = (location) => location.floor === view.floor
        && location.x >= view.x && location.x < view.x + view.cols
        && location.y >= view.y && location.y < view.y + view.rows;
    const center = (location) => ({
        x: padding + (location.x - view.x) * (width + gapX) + width / 2,
        y: padding + (location.y - view.y) * (height + gapY) + height / 2
    });
    const gateOf = (location, code) => {
        const exit = Object.entries(location.exits).find(([, target]) => target === code);
        return exit ? location.gates[exit[0]] : undefined;
    };
    const shown = map.locations.filter(visible);

    const edges = [];
    const locks = [];
    for (const location of shown) {
        for (const code of Object.values(location.exits)) {
            const target = byCode.get(code);
            if (!target) {
                continue;
            }
            const from = center(location);
            const to = center(target);
            const gate = gateOf(location, code) || gateOf(target, location.code);
            const classes = ["edge"];
            if (gate) classes.push("gated");
            if (!visible(target) || location.code > code) {
                continue;
            }
            const open = (location.code === here && walkable.has(code)) || (code === here && walkable.has(location.code));
            if (open) classes.push("open");
            edges.push(svg("line", {x1: from.x, y1: from.y, x2: to.x, y2: to.y, class: classes.join(" ")}));
            if (gate) {
                locks.push(svg("text", {x: (from.x + to.x) / 2, y: (from.y + to.y) / 2, class: "lock"},
                    svg("title", {}, `Requires ${gate.join(", ")}`), "🔒"));
            }
        }
    }

    const mini = Boolean(view.mini);
    const defs = svg("defs");
    const inWindow = (location) => location.x >= view.x && location.x < view.x + view.cols
        && location.y >= view.y && location.y < view.y + view.rows;
    const ghosts = [
        {floor: view.floor - 1, dx: 12, dy: 10, kind: "below", badge: "▼"},
        {floor: view.floor + 1, dx: -12, dy: -10, kind: "above", badge: "▲"}
    ].flatMap(({floor, dx, dy, kind, badge}) => map.locations
        .filter((location) => location.floor === floor && location.discovered && inWindow(location))
        .map((location) => {
            const {x, y} = center(location);
            const box = {x: x - width / 2 + dx, y: y - height / 2 + dy, width, height, rx: 8};
            const clipId = `clip-${element.id}-ghost-${location.code}`;
            defs.append(svg("clipPath", {id: clipId}, svg("rect", box)));
            return svg("g", {class: `ghost ghost-${kind}`},
                svg("title", {}, `${location.name} (floor ${floor > 0 ? "+" : ""}${floor})`),
                svg("rect", {...box, class: "tile"}),
                svg("image", {
                    href: `assets/img/locations/${location.code.toLowerCase()}.webp`,
                    x: box.x, y: box.y, width, height,
                    preserveAspectRatio: "xMidYMid slice", "clip-path": `url(#${clipId})`
                }),
                svg("text", {x: kind === "below" ? box.x + width - 9 : box.x + 9,
                    y: kind === "below" ? box.y + height - 7 : box.y + 9, class: "ghost-badge"}, badge));
        }));
    const canTravel = Boolean(current && current.waypoint && !state.encounter && !state.run);
    const nodes = shown.map((location) => {
        const {x, y} = center(location);
        const direction = walkable.get(location.code);
        const travel = !direction && canTravel && location.waypoint && location.code !== here;
        const classes = ["node"];
        if (!location.discovered) classes.push("unknown");
        if (location.safe) classes.push("safe");
        if (location.waypoint) classes.push("waypoint");
        if (location.code === here) classes.push("current");
        if (!mini && (direction || travel)) classes.push("reachable");
        const box = {x: x - width / 2, y: y - height / 2, width, height, rx: 8};
        const text = location.discovered
            ? mapTile(location, box, defs, `${element.id}-${location.code}`, mini)
            : svg("text", {x, y}, "???");
        const gate = direction && current.gates[direction];
        const name = location.discovered ? location.name : "somewhere unexplored";
        const title = location.code === here
            ? `${location.name} (you are here)`
            : direction
                ? `Walk ${direction.toLowerCase()} to ${name}${gate ? ` (requires ${gate.join(", ")})` : ""}`
                : travel
                    ? `Take the waypoint to ${location.name}`
                    : location.waypoint
                        ? `${location.name} (safehouse with a waypoint)`
                        : location.discovered ? location.name : "Unexplored";
        const stairs = ["UP", "DOWN"].filter((vertical) => location.exits[vertical]);
        const node = svg("g", {class: classes.join(" ")},
            svg("title", {}, title),
            svg("rect", {...box, class: "tile"}),
            text);
        if (stairs.length) {
            const mark = svg("text", {x: x - width / 2 + 9, y: y - height / 2 + 10, class: "stairs"},
                svg("title", {}, mini
                    ? `Stairs ${stairs.map((vertical) => vertical.toLowerCase()).join(" and ")}`
                    : `Stairs ${stairs.map((vertical) => vertical.toLowerCase()).join(" and ")}: click to look at that floor`),
                stairs.length === 2 ? "⇅" : EXIT_SPOTS[stairs[0]].arrow);
            if (!mini) {
                mark.addEventListener("click", (event) => {
                    event.stopPropagation();
                    showMapFloor(view.floor + (stairs.includes("UP") ? 1 : -1));
                });
            }
            node.append(mark);
        }
        if (location.waypoint) {
            node.append(svg("text", {x: x + width / 2 - 10, y: y - height / 2 + 10, class: "waypoint-mark"},
                svg("title", {}, "Safehouse with a waypoint"), "⛺"));
        }
        const go = mini ? null : direction ? () => goThrough(direction) : travel ? () => travelTo(location.code) : null;
        if (go) {
            node.setAttribute("tabindex", "0");
            node.setAttribute("role", "button");
            node.addEventListener("click", go);
            node.addEventListener("keydown", (event) => {
                if (event.key === "Enter" || event.key === " ") {
                    event.preventDefault();
                    go();
                }
            });
        }
        return node;
    });

    const svgWidth = padding * 2 + view.cols * (width + gapX) - gapX;
    const svgHeight = padding * 2 + view.rows * (height + gapY) - gapY;
    element.setAttribute("viewBox", `0 0 ${svgWidth} ${svgHeight}`);
    element.replaceChildren(defs, ...ghosts, ...edges, ...nodes, ...locks, ...dungeonBadges(shown, center, here));
}

export const MAP_MARKERS = {
    QUEST_TURN_IN: {icon: "❓", title: "Someone is waiting for your report"},
    QUEST_OFFER: {icon: "❗", title: "Someone has a quest for you"},
    SHOP: {icon: "🏪", title: "Shop"},
    HEALER: {icon: "🍵", title: "Healer"},
    WORKBENCH: {icon: "🔨", title: "Workbench"}
};

export function mapTile(location, box, defs, id, mini) {
    const clipId = `clip-${id}`;
    defs.append(svg("clipPath", {id: clipId}, svg("rect", box)));
    const image = svg("image", {
        href: `assets/img/locations/${location.code.toLowerCase()}.webp`,
        x: box.x, y: box.y, width: box.width, height: box.height,
        preserveAspectRatio: "xMidYMid slice", "clip-path": `url(#${clipId})`, class: "thumb"
    });
    image.addEventListener("error", () => image.remove());
    const parts = [image];
    if (!mini) {
        const lines = mapLabel(location.name);
        const band = lines.length === 2 ? 30 : 18;
        const cx = box.x + box.width / 2;
        parts.push(
            svg("rect", {x: box.x, y: box.y + box.height - band, width: box.width, height: band,
                "clip-path": `url(#${clipId})`, class: "label-band"}),
            svg("text", {x: cx, y: box.y + box.height - band / 2 - (lines.length - 1) * 6, class: "label"},
                ...lines.map((line, index) => svg("tspan", {x: cx, dy: index === 0 ? 0 : 12}, line))));
    }
    parts.push(svg("rect", {...box, class: "tile-border"}));
    const markers = location.markers || [];
    const size = mini ? 22 : 13;
    const step = size + 8;
    const startX = box.x + box.width / 2 - ((markers.length - 1) * step) / 2;
    const markerY = box.y + (mini ? box.height / 2 : 15);
    markers.forEach((marker, index) => {
        const cx = startX + index * step;
        parts.push(svg("g", {class: `marker marker-${marker.toLowerCase()}`},
            svg("title", {}, MAP_MARKERS[marker].title),
            svg("circle", {cx, cy: markerY, r: size * 0.72}),
            svg("text", {x: cx, y: markerY + 1, style: `font-size: ${size}px`}, MAP_MARKERS[marker].icon)));
    });
    return svg("g", {}, ...parts);
}
