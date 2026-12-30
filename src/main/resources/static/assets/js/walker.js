import {EXIT_SPOTS, REDUCED_MOTION, SCENE_DEBUG} from "./config.js";
import {$, state, svg} from "./core.js";
import {SCENE_PATHS} from "../scene-paths.js";
import {move} from "./world.js";

export const GROUND_TOP = 50;
export const WALK_PACE = 1.7;
export const WALKER_HOME = {x: 30, y: 88};
export const PERSPECTIVE = [40, 0.7, 95, 1.35];
export const WALKER_HEIGHT = 0.19;
export const OPPOSITE = {NORTH: "SOUTH", SOUTH: "NORTH", EAST: "WEST", WEST: "EAST", UP: "DOWN", DOWN: "UP"};
export const walker = {x: WALKER_HOME.x, y: WALKER_HOME.y, animation: null, token: 0, sheet: null};

export function between(value, low, high) {
    return Math.min(high, Math.max(low, value));
}

export function sceneGraph() {
    return state.run || !state.character ? null : SCENE_PATHS[state.character.location.code] || null;
}

export function groundPoint({x, y}) {
    const view = state.view || {left: 5, right: 95, floor: 96};
    const top = sceneGraph() ? 0 : GROUND_TOP;
    return {x: between(x, view.left + 3, view.right - 3), y: between(y, top, view.floor)};
}

export function walkerDepth(y) {
    const graph = sceneGraph();
    const [farY, farScale, nearY, nearScale] = graph?.perspective || PERSPECTIVE;
    const depth = farScale + (nearScale - farScale) * (y - farY) / (nearY - farY);
    return between(depth, Math.min(farScale, 0.6), nearScale) * (graph?.scale || 1);
}

export function walkerFrame({x, y}, extra = {}) {
    return {left: `${x}%`, top: `${y}%`, scale: String(walkerDepth(y).toFixed(3)), opacity: "1", ...extra};
}

export function placeWalker(point) {
    walker.animation?.cancel();
    walker.animation = null;
    walker.token++;
    Object.assign(walker, groundPoint(point));
    const node = $("#walker");
    Object.assign(node.style, walkerFrame(walker));
    node.classList.remove("walking");
}

export function walkerNow() {
    const node = $("#walker");
    if (!walker.animation) {
        return {x: walker.x, y: walker.y};
    }
    const box = $("#scene").getBoundingClientRect();
    const style = getComputedStyle(node);
    return {x: parseFloat(style.left) / box.width * 100, y: parseFloat(style.top) / box.height * 100};
}

export function sceneDistance(from, to) {
    return Math.hypot((to.x - from.x) * 16, (to.y - from.y) * 9);
}

export function graphPoint(graph, name) {
    const [x, y] = graph.nodes[name];
    return {x, y};
}

export function onGraph(graph, point) {
    let best = null;
    for (const [a, b] of graph.links) {
        const from = graphPoint(graph, a);
        const to = graphPoint(graph, b);
        const dx = (to.x - from.x) * 16;
        const dy = (to.y - from.y) * 9;
        const length = dx * dx + dy * dy;
        const t = length ? between((((point.x - from.x) * 16) * dx + ((point.y - from.y) * 9) * dy) / length, 0, 1) : 0;
        const spot = {x: from.x + (to.x - from.x) * t, y: from.y + (to.y - from.y) * t};
        const distance = sceneDistance(point, spot);
        if (!best || distance < best.distance) {
            best = {point: spot, a, b, distance};
        }
    }
    return best;
}

export function graphRoute(graph, from, to) {
    const start = onGraph(graph, from);
    const end = onGraph(graph, to);
    if (!start || !end) {
        return [to];
    }
    if ((start.a === end.a && start.b === end.b) || sceneDistance(start.point, end.point) < 0.5) {
        return [start.point, end.point];
    }
    const cost = new Map([[start.a, sceneDistance(start.point, graphPoint(graph, start.a))],
        [start.b, sceneDistance(start.point, graphPoint(graph, start.b))]]);
    const previous = new Map();
    const open = new Set(cost.keys());
    const neighbours = (name) => graph.links.flatMap(([a, b]) => a === name ? [b] : b === name ? [a] : []);
    while (open.size) {
        const name = [...open].reduce((low, next) => cost.get(next) < cost.get(low) ? next : low);
        open.delete(name);
        for (const next of neighbours(name)) {
            const total = cost.get(name) + sceneDistance(graphPoint(graph, name), graphPoint(graph, next));
            if (!cost.has(next) || total < cost.get(next)) {
                cost.set(next, total);
                previous.set(next, name);
                open.add(next);
            }
        }
    }
    const finish = [end.a, end.b]
        .filter((name) => cost.has(name))
        .reduce((low, next) => cost.get(next) + sceneDistance(graphPoint(graph, next), end.point)
            < cost.get(low) + sceneDistance(graphPoint(graph, low), end.point) ? next : low);
    const names = [finish];
    while (previous.has(names[0])) {
        names.unshift(previous.get(names[0]));
    }
    return [start.point, ...names.map((name) => graphPoint(graph, name)), end.point];
}

export async function walkLeg(node, from, to, token, fromExtra = {}, toExtra = {}, least = 0) {
    const box = $("#scene").getBoundingClientRect();
    const distance = Math.hypot((to.x - from.x) * box.width, (to.y - from.y) * box.height) / 100;
    if (distance < 2 && !least) {
        return true;
    }
    const size = parseFloat(node.style.getPropertyValue("--walker-size")) || 150;
    const speed = WALK_PACE * size * (walkerDepth(from.y) + walkerDepth(to.y)) / 2;
    if (Math.abs(to.x - from.x) > 0.5) {
        node.classList.toggle("facing-left", to.x < from.x);
    }
    const animation = node.animate([walkerFrame(from, fromExtra), walkerFrame(to, toExtra)],
        {duration: between(distance / speed * 1000, Math.max(120, least), 2400), easing: "linear", fill: "forwards"});
    walker.animation = animation;
    try {
        await animation.finished;
    } catch {
        return false;
    }
    return token === walker.token;
}

export async function walkTo(point) {
    const node = $("#walker");
    const from = walkerNow();
    const graph = sceneGraph();
    const route = (graph ? graphRoute(graph, from, point) : [from, point]).map(groundPoint);
    const target = route.at(-1);
    walker.animation?.cancel();
    const token = ++walker.token;
    if (REDUCED_MOTION.matches || node.offsetParent === null) {
        placeWalker(target);
        return true;
    }
    node.classList.add("walking");
    let here = groundPoint(from);
    for (const stop of route) {
        if (!await walkLeg(node, here, stop, token)) {
            return false;
        }
        here = stop;
    }
    placeWalker(target);
    return true;
}

export async function approach(point, action) {
    if (state.encounter || state.run) {
        return action();
    }
    if (await walkTo(point)) {
        return action();
    }
}

export function standSpot(key, position) {
    const graph = sceneGraph();
    const node = graph?.spots?.[key];
    return node ? graphPoint(graph, node) : besideSpot(position);
}

export function beyondEdge(side, point) {
    const view = state.view || {left: 5, right: 95, floor: 96};
    return {
        WEST: {x: view.left - 14, y: point.y},
        EAST: {x: view.right + 14, y: point.y},
        NORTH: {x: point.x, y: point.y - 5},
        SOUTH: {x: point.x, y: 118},
        UP: {x: point.x, y: point.y - 3},
        DOWN: {x: point.x, y: point.y + 3}
    }[side] || point;
}

export function fadeExtra(side, point) {
    return side === "NORTH" ? {opacity: "0", scale: String((walkerDepth(point.y) * 0.75).toFixed(3))} : {opacity: "0"};
}

export async function leaveScene(side) {
    const node = $("#walker");
    if (REDUCED_MOTION.matches || node.offsetParent === null) {
        return;
    }
    const from = walkerNow();
    const token = ++walker.token;
    node.classList.add("walking");
    await walkLeg(node, from, beyondEdge(side, from), token, {}, fadeExtra(side, from), 320);
}

export function besideSpot(position) {
    if (sceneGraph()) {
        return position;
    }
    const side = walker.x < position.x ? -7 : 7;
    return {x: position.x + side, y: position.y + 10};
}

export function exitPoint(exit) {
    return exit.position || EXIT_SPOTS[exit.direction];
}

export function goThrough(direction) {
    const exit = state.character?.location.exits.find((candidate) => candidate.direction === direction);
    if (!exit) {
        return move(direction);
    }
    return approach(standSpot(direction, exitPoint(exit)), async () => {
        const before = state.character.location.code;
        if (!exit.requirements.length) {
            await leaveScene(direction);
        }
        await move(direction);
        if (state.character.location.code === before && !state.encounter) {
            placeWalker(walker);
        }
    });
}

export function nearestNode(graph, point) {
    return Object.keys(graph.nodes).reduce((low, next) =>
        sceneDistance(point, graphPoint(graph, next)) < sceneDistance(point, graphPoint(graph, low)) ? next : low);
}

export function homeSpot() {
    const graph = sceneGraph();
    if (!graph) {
        return WALKER_HOME;
    }
    return graphPoint(graph, graph.home || nearestNode(graph, WALKER_HOME));
}

export function arrivalSpot(location) {
    const exit = location.exits.find((candidate) => candidate.direction === OPPOSITE[state.arrivedFrom]);
    state.arrivedFrom = null;
    if (!exit) {
        return homeSpot();
    }
    const spot = exitPoint(exit);
    const graph = sceneGraph();
    if (graph) {
        const name = nearestNode(graph, spot);
        const link = graph.links.find((pair) => pair.includes(name));
        const here = graphPoint(graph, name);
        if (!link) {
            return here;
        }
        const next = graphPoint(graph, link[0] === name ? link[1] : link[0]);
        return {x: here.x + (next.x - here.x) * 0.4, y: here.y + (next.y - here.y) * 0.4};
    }
    return {x: spot.x + (50 - spot.x) * 0.2, y: spot.y + 14};
}

export function walkOnScene(event) {
    if (state.encounter || event.button !== 0 || (event.target !== event.currentTarget && event.target.id !== "scene-exits")) {
        return;
    }
    const box = event.currentTarget.getBoundingClientRect();
    walkTo({x: (event.clientX - box.left) / box.width * 100, y: (event.clientY - box.top) / box.height * 100});
}

export function drawScenePaths() {
    const graph = sceneGraph();
    $("#scene-paths")?.remove();
    if (!SCENE_DEBUG || !graph) {
        return;
    }
    const lines = graph.links.map(([a, b]) => svg("line", {
        x1: graph.nodes[a][0], y1: graph.nodes[a][1], x2: graph.nodes[b][0], y2: graph.nodes[b][1], class: "scene-path"
    }));
    const dots = Object.entries(graph.nodes).map(([name, [x, y]]) =>
        svg("circle", {cx: x, cy: y, r: 0.8, class: "scene-node"}, svg("title", {}, name)));
    $("#scene").append(svg("svg", {id: "scene-paths", class: "scene-paths", viewBox: "0 0 100 100",
        preserveAspectRatio: "none"}, ...lines, ...dots));
}

export function useWalkSheet(src) {
    const sheet = src.replace(/.webp$/, "_walk.webp");
    if (walker.sheet === sheet) {
        return;
    }
    walker.sheet = sheet;
    $("#walker").classList.remove("sheet");
    const probe = new Image();
    probe.onload = () => {
        if (walker.sheet === sheet) {
            $("#walker-sheet").src = sheet;
            $("#walker").classList.add("sheet");
        }
    };
    probe.src = sheet;
}
