import {logout} from "./auth.js";
import {SVG_NS} from "./config.js";

export const state = {
    token: null,
    username: null,
    authMode: "login",
    character: null,
    map: null,
    encounter: null,
    target: null,
    shop: null,
    workbench: null,
    inventory: null,
    inventoryFilter: "all",
    quests: [],
    questFilter: "active",
    selectedItem: null,
    skillTree: null,
    classes: null,
    attributes: null,
    pendingPoints: {},
    dungeons: [],
    run: null,
    sceneCode: null,
    busy: false
};

export const $ = (selector) => document.querySelector(selector);

export function el(tag, props = {}, ...children) {
    const node = document.createElement(tag);
    Object.assign(node, props);
    node.append(...children.filter((child) => child !== null && child !== undefined));
    return node;
}

export const storage = {
    get(key) {
        try {
            return localStorage.getItem(key);
        } catch {
            return null;
        }
    },
    set(key, value) {
        try {
            localStorage.setItem(key, value);
        } catch {
        }
    },
    remove(key) {
        try {
            localStorage.removeItem(key);
        } catch {
        }
    }
};

export class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

export async function api(method, path, body) {
    const headers = {};
    if (body !== undefined) {
        headers["Content-Type"] = "application/json";
    }
    if (state.token) {
        headers.Authorization = `Bearer ${state.token}`;
    }
    const response = await fetch(`/api${path}`, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body)
    });
    if (response.status === 401 && state.token) {
        logout("Session expired. Much sad. Please log in again.");
        throw new ApiError(401, "Session expired");
    }
    const text = await response.text();
    const data = text ? JSON.parse(text) : null;
    if (!response.ok) {
        const fieldErrors = data && data.errors
            ? Object.entries(data.errors).map(([field, message]) => `${field} ${message}`).join(", ")
            : "";
        throw new ApiError(response.status, fieldErrors || (data && data.detail) || `Request failed (${response.status})`);
    }
    return data;
}

export function decodeToken(token) {
    try {
        const payload = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
        return JSON.parse(atob(payload));
    } catch {
        return null;
    }
}

export function show(screen) {
    for (const id of ["auth", "characters", "game"]) {
        $(`#${id}`).hidden = id !== screen;
    }
    $("#session").hidden = screen === "auth";
    $("#session-user").textContent = state.username ? `@${state.username}` : "";
}

export async function guarded(action, onError = (error) => log(error.message, "error")) {
    if (state.busy) {
        return;
    }
    state.busy = true;
    try {
        await action();
    } catch (error) {
        if (error.status !== 401 || !state.token) {
            onError(error);
        }
    } finally {
        state.busy = false;
    }
}

export function svg(tag, attributes = {}, ...children) {
    const node = document.createElementNS(SVG_NS, tag);
    for (const [name, value] of Object.entries(attributes)) {
        node.setAttribute(name, value);
    }
    node.append(...children);
    return node;
}

export function lineTone(line) {
    const name = state.character ? state.character.name : "";
    if (/VICTORY|QUEST COMPLETE| cleared! |Hoard prize|empties the bag/.test(line)) return "good";
    if (/stays in the tunnels|This run is over| flees /.test(line)) return "bad";
    if (/into the bag|Into the bag|^\+\d+ gold\.$|^\+.+\(\w+\)\.$/.test(line)) return "loot";
    if (/^Room cleared/.test(line)) return "system";
    if (/LEVEL UP| feels lucky/.test(line)) return "level";
    if (/ heals \d+ HP/.test(line)) return "good";
    if (/^Loot!|^Crafted | receives | finds \d+ gold/.test(line)) return "loot";
    if (/faints|DEFEAT|ENRAGED/.test(line)) return "bad";
    if (/ is poisoned| is stunned| poison damage| can.t move/.test(line)) return line.startsWith(name) ? "hurt" : "hit";
    if (line.replace(/^CRITICAL! /, "").startsWith(`${name} loses`)) return "hurt";
    if (/ loses \d+ HP| is down!/.test(line)) return "hit";
    if (/ gains \d+ EXP|Quest progress/.test(line)) return "system";
    if (/ dodges/.test(line)) return "muted";
    return "";
}

export function log(text, tone = lineTone(text)) {
    const list = $("#log");
    list.append(el("li", {className: tone, textContent: text}));
    while (list.children.length > 300) {
        list.firstChild.remove();
    }
    list.scrollTop = list.scrollHeight;
}
