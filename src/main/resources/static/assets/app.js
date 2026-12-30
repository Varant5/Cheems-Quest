"use strict";

const TOKEN_KEY = "cheemsquest.token";
const CHARACTER_KEY = "cheemsquest.character";
const SLOT_ORDER = ["WEAPON", "OFF_HAND", "HEAD", "NECK", "BODY", "GLOVES", "BOOTS", "RING"];
const RARITY_ORDER = ["COMMON", "RARE", "EPIC", "LEGENDARY"];
const KEY_DIRECTIONS = {
    ArrowUp: "NORTH", w: "NORTH",
    ArrowDown: "SOUTH", s: "SOUTH",
    ArrowLeft: "WEST", a: "WEST",
    ArrowRight: "EAST", d: "EAST",
    r: "UP", f: "DOWN"
};
const TALENT_ICONS = {
    BONK: "🔨", BITE: "🦷", BONKING_SPIN: "🌀", STUNNING_RESPECT: "🫡", STONKS: "📈",
    BREAKTHROUGH: "⛏️", RAGE: "💢", DEMOLISHING_STRIKE: "💥", REFLECTING: "🪞", BIG_BONKER: "🏏", WEATHERPROOF_FUR: "☂️",
    STAFF_HIT: "🪄", FIRE_BREATH: "🔥", FLAME_CIRCLE: "⭕", WATER_SPLASH: "💦", STORM: "⛈️", EARTH_SPIKE: "🪨",
    SAND_STORM: "🏜️", EARTHQUAKE: "🌋", THUNDER_STRIKE: "⚡", CHAIN_LIGHTNING: "🌩️", LIGHTNING_SPEED: "💨", MANA_NAP: "💤",
    CLAW_SWIPE: "🐾", DOUBLE_TAP: "✌️", FAST_ATTACK: "⚡", IN_THE_SHADOW: "🌑", BACKSTAB: "🗡️", TOXIC_FLASK: "🧪",
    SHANK: "🔪", STEAL: "👛", PARALYZING_DART: "🎯", FLASH_BANG: "💥", SNEAKY_STAB: "🥷", FROM_THE_SHADOW: "🌘",
    SHARP_CLAWS: "🦴",
    BUFF_PAWS: "💪", EXTRA_CHONK: "🍖", SUCH_WEALTH: "💰", THICC_FUR: "🛡️", CRITICAL_BORK: "🎯", BIG_BRAIN: "🧠",
    GALAXY_BRAIN: "🌌", COMFY_ROBE: "🥋", QUICK_PAWS: "👟", LUCKY_TAIL: "🍀"
};
const PASSIVE_TEXT = {
    STRENGTH: (amount) => `+${amount} STR`,
    AGILITY: (amount) => `+${amount} AGI`,
    INTELLIGENCE: (amount) => `+${amount} INT`,
    VITALITY: (amount) => `+${amount} VIT`,
    LUCK: (amount) => `+${amount} LUCK`,
    DEFENSE: (amount) => `+${amount} DEF`,
    MAGIC_DEFENSE: (amount) => `+${amount} MDEF`,
    ALL_DEFENSE: (amount) => `+${amount} DEF, +${amount} MDEF`,
    GOLD_PERCENT: (amount) => `+${amount}% gold from fights`,
    CRIT_PERCENT: (amount) => `+${amount}% crit`,
    EXPERIENCE_PERCENT: (amount) => `+${amount}% EXP`,
    PHYSICAL_DAMAGE_PERCENT: (amount) => `+${amount}% physical damage`,
    MAGIC_DAMAGE_PERCENT: (amount) => `+${amount}% magic damage`,
    FIRE_DAMAGE_PERCENT: (amount) => `+${amount}% fire damage`,
    WATER_DAMAGE_PERCENT: (amount) => `+${amount}% water damage`,
    EARTH_DAMAGE_PERCENT: (amount) => `+${amount}% earth damage`,
    LIGHTNING_DAMAGE_PERCENT: (amount) => `+${amount}% lightning damage`,
    FIRE_RESIST: (amount) => `+${amount}% fire resist`,
    WATER_RESIST: (amount) => `+${amount}% water resist`,
    EARTH_RESIST: (amount) => `+${amount}% earth resist`,
    LIGHTNING_RESIST: (amount) => `+${amount}% lightning resist`,
    ALL_RESIST: (amount) => `+${amount}% resist to every element`,
    BONK_STUN_PERCENT: (amount) => `Home Run: Bonk stuns ${amount}% of the time`,
    SPELL_COST_DISCOUNT_PERCENT: (amount) => `elemental spells cost ${amount}% less`,
    FROST_AURA_PERCENT: (amount) => `Frost Aura: ${amount}% chance to slow whoever claws you`,
    REACTION_DAMAGE_PERCENT: (amount) => `+${amount}% reaction damage`,
    START_HIDDEN_TURNS: () => "starts every fight hidden"
};
const ELEMENTS = [
    {key: "fire", name: "Fire", icon: "🔥"},
    {key: "water", name: "Water", icon: "💧"},
    {key: "earth", name: "Earth", icon: "🪨"},
    {key: "lightning", name: "Lightning", icon: "⚡"}
];
const GEAR_REQUIREMENTS = {
    TWO_HANDED_WEAPON: {text: "a two-handed weapon", met: (loadout) => loadout.twoHanded},
    SHIELD: {text: "a shield", met: (loadout) => loadout.offHand === "SHIELD"},
    OFF_HAND_BLADE: {text: "an off-hand blade", met: (loadout) => ["DAGGER", "HIDDEN_BLADE"].includes(loadout.offHand)}
};
const ELEMENT_DAMAGE = {
    FIRE_DAMAGE_PERCENT: "FIRE",
    WATER_DAMAGE_PERCENT: "WATER",
    EARTH_DAMAGE_PERCENT: "EARTH",
    LIGHTNING_DAMAGE_PERCENT: "LIGHTNING"
};
const SLOT_LABELS = {OFF_HAND: "OFF-HAND"};
const OFF_HAND_KINDS = {SHIELD: "Shield", TOME: "Tome", ORB: "Orb", DAGGER: "Dagger", HIDDEN_BLADE: "Hidden blade"};
const ATTRIBUTES = [
    {key: "strength", label: "STR", name: "Strength", icon: "💪"},
    {key: "agility", label: "AGI", name: "Agility", icon: "🐾"},
    {key: "intelligence", label: "INT", name: "Intelligence", icon: "🧠"},
    {key: "vitality", label: "VIT", name: "Vitality", icon: "❤️"},
    {key: "luck", label: "LUCK", name: "Luck", icon: "🍀"}
];
const FIRST_ITEM_KEY = 6;
const FLOW_LAYOUT = "(orientation: portrait) and (max-width: 1024px), (max-width: 600px)";
const STATUS_ICONS = {
    POISON: {icon: "☠️", label: "Poisoned"},
    STUN: {icon: "💫", label: "Stunned"},
    DROWSY: {icon: "😴", label: "Drowsy"},
    BLIND: {icon: "📸", label: "Blinded", note: "the next attack misses"},
    BLEED: {icon: "🩸", label: "Bleeding"},
    VULNERABLE: {icon: "🎯", label: "Wide open", note: "the next hit on it crits"},
    SHADES: {icon: "😎", label: "Shades on", note: "immune to flashes"},
    PUMPED: {icon: "💪", label: "Pumped", note: "the next hit deals 60% more"},
    ROBBED: {icon: "👛", label: "Robbed", note: "pockets already empty"},
    BURN: {icon: "🔥", label: "Burning", note: (power) => `${power} damage per turn`},
    WET: {icon: "💧", label: "Wet", note: "soaked through"},
    SLOW: {icon: "🐌", label: "Slowed", note: (power) => `${power}% less dodge`},
    SHOCKED: {icon: "⚡", label: "Shocked", note: (power) => `${power}% chance to lose the turn`},
    ARMOR_SHRED: {icon: "🪓", label: "Armor shred", note: (power) => `${power}% less physical defense`},
    MELTED: {icon: "🌋", label: "Melted", note: (power) => `${power}% lower resistances`},
    HIDDEN: {icon: "🥷", label: "Hidden", note: (power) => `+${power}% dodge`},
    PROTECTED: {icon: "🛡️", label: "Protected", note: (power) => `${power}% less damage taken`},
    REFLECT: {icon: "🪞", label: "Reflect", note: (power) => `${power}% of damage bounces back`},
    RAGE: {icon: "😤", label: "Rage", note: (power) => `${power}% more damage`},
    HASTE: {icon: "💨", label: "Haste", note: (power) => `two moves per turn, ${power} left`},
    BONUS_ACTION: {icon: "⏩", label: "Extra move", note: "acts again before the enemies"}
};
const LASTING_STATUSES = ["BLIND", "VULNERABLE", "PUMPED", "BONUS_ACTION", "HASTE"];
const SKILL_BLOCKERS = {MANA_NAP: "DROWSY"};
const OBJECTIVE_VERBS = {DEFEAT_ENEMY: "Defeat", VISIT_LOCATION: "Visit", COLLECT_ITEM: "Find", CLEAR_DUNGEON: "Clear"};
const EXIT_SPOTS = {
    NORTH: {x: 50, y: 26, arrow: "↑", key: "W"},
    SOUTH: {x: 50, y: 88, arrow: "↓", key: "S"},
    WEST: {x: 9, y: 56, arrow: "←", key: "A"},
    EAST: {x: 91, y: 56, arrow: "→", key: "D"},
    UP: {x: 25, y: 45, arrow: "⇧", key: "R"},
    DOWN: {x: 75, y: 45, arrow: "⇩", key: "F"}
};
const VERTICAL = new Set(["UP", "DOWN"]);
const TYPE_DELAY = 18;
const ENEMY_POSES = {
    BUFF_DOGE: {
        FLEX: "buff_doge_flex",
        PROTEIN_SHAKE: "buff_doge_drink",
        LEG_DAY_STOMP: "buff_doge_phase2_attack",
        "BONK@2": "buff_doge_phase2_attack",
        PHASE_SHIFT: "buff_doge_phase2_roar"
    },
    GOLD_DIGGER_DOGE: {
        BONK: "gold_digger_doge_swing",
        BONKING_SPIN: "gold_digger_doge_spin"
    },
    SNOW_DOGE: {
        HEADBUTT: "snow_doge_charge",
        FROST_BREATH: "snow_doge_phase2_breath",
        PHASE_SHIFT: "snow_doge_phase2_roar"
    },
    HEAD_LIBRARIAN: {
        BRAIN_FREEZE: "head_librarian_cast",
        BORK_BOLT: "head_librarian_cast",
        SUCH_FIREBALL: "head_librarian_phase2_cast",
        MUCH_ZAP_STORM: "head_librarian_phase2_cast",
        PHASE_SHIFT: "head_librarian_phase2_roar"
    },
    LICH_DOGE: {
        BORK_BOLT: "lich_doge_cast",
        TOXIC_DROOL: "lich_doge_cast",
        SUCH_FIREBALL: "lich_doge_phase2_cast",
        RAISE_DEAD: "lich_doge_phase2_rise"
    },
    BANKER_DOGE: {
        CARNET_TOSS: "banker_doge_throw",
        "CARNET_TOSS@2": "banker_doge_phase2_attack",
        BITE: "banker_doge_phase2_attack",
        STUNNING_RESPECT: "banker_doge_phase2_attack",
        PHASE_SHIFT: "banker_doge_phase2_roar"
    }
};
const ENEMY_IDLE = {
    CAVE_BAT_SHIBE: "flutter",
    PIXIE_DOGE: "flutter",
    HAUNTED_BOOK_DOGE: "sway",
    LICH_DOGE: "hover",
    BUFF_DOGE: "sway",
    SNOW_DOGE: "sway",
    GOLD_DIGGER_DOGE: "sway",
    HEAD_LIBRARIAN: "sway",
    BANKER_DOGE: "sway",
    UPPERPART_DOGE: "sway",
    TOWN_WATCH_DOGE: "sway",
    INFLUENCER_DOGE: "sway",
    APPRENTICE_CORGI_MAGE: "sway",
    LIL_DOGE: "hop",
    FITNESS_DOGE: "hop",
    PICKPOCKET_SHIBE: "hop",
    NEW_YEAR_NEW_ME_DOGE: "hop",
    MOUNTAIN_GOAT_DOGE: "hop",
    KAREN_DOGE: "stomp",
    SOGGY_SHIBE: "shiver",
    MUSHROOM_SHIBE: "squish",
    ARCANE_GARGOYLE: "still",
    SKELETON_DOGE: "rattle"
};
const POSE_DURATION = 900;
const ENEMY_SCALE = {
    BUFF_DOGE: 1.45,
    SNOW_DOGE: 1.4,
    LICH_DOGE: 1.4,
    GOLD_DIGGER_DOGE: 1.35,
    HEAD_LIBRARIAN: 1.35,
    ARCANE_GARGOYLE: 1.2,
    UPPERPART_DOGE: 1.2,
    BANKER_DOGE: 1.4
};
const AURA_PARTS = {
    STUN: 3, POISON: 3, BLEED: 2, DROWSY: 2, PUMPED: 1, VULNERABLE: 1, BLIND: 0, SHADES: 1, ROBBED: 0,
    BURN: 3, WET: 2, SLOW: 1, SHOCKED: 2, ARMOR_SHRED: 1, MELTED: 2, HIDDEN: 0, PROTECTED: 1, REFLECT: 1, RAGE: 2,
    HASTE: 2, BONUS_ACTION: 0
};
const BREATH = {normal: 2.6, boss: 3.4, winded: 1.1};
const WINDED_BELOW = 0.25;
const STAGE_SPOTS = {
    DEFAULT: {hero: {x: 14, y: 94}, foes: {x: 66, y: 88}},
    BUFF_DOGE_FITNESS: {hero: {x: 40, y: 86}, foes: {x: 74, y: 86}},
    BUFF_DOGE_WEIGHT_ROOM: {hero: {x: 30, y: 88}, foes: {x: 66, y: 86}},
    BUFF_DOGE_BASEMENT: {hero: {x: 28, y: 92}, foes: {x: 60, y: 88}}
};
const MAP_CELL = {width: 112, height: 64, gapX: 26, gapY: 22, padding: 16};
const SVG_NS = "http://www.w3.org/2000/svg";
const PLAYER = -1;
const BEAT_DELAYS = {DEFAULT: 420, SKILL: 300, DOWN: 650, PHASE_SHIFT: 1000, SUMMON: 900};
const FX_TARGET_BEATS = new Set(["HIT", "CRITICAL", "MISS", "STATUS"]);
const REDUCED_MOTION = window.matchMedia("(prefers-reduced-motion: reduce)");
const SCENE_DEBUG = new URLSearchParams(window.location.search).get("debug") === "scene";
const ITEM_FALLBACK_ICONS = {
    WEAPON: "🗡️", OFF_HAND: "🛡️", HEAD: "🎩", NECK: "📿", BODY: "🧥", GLOVES: "🧤", BOOTS: "🥾", RING: "💍",
    HEAL: "🍔", GUARANTEED_CRIT: "🎲", PERMANENT_MAIN_ATTRIBUTE: "🪙", MATERIAL: "💎",
    RESTORE_MANA: "🧪", RESTORE_STAMINA: "🦴"
};
const RESTORED_RESOURCE = {RESTORE_MANA: "MANA", RESTORE_STAMINA: "STAMINA"};
const HERO_AVATARS = {
    WARRIOR: "assets/img/hero/cheems.webp",
    MAGE: "assets/img/hero/mage.webp",
    ROGUE: "assets/img/hero/rogue.webp"
};
const LEGENDARY_AVATARS = {
    WARRIOR: "assets/img/hero/hero_baseball.webp",
    MAGE: "assets/img/hero/mage_legendary.webp",
    ROGUE: "assets/img/hero/rogue_legendary.webp"
};
const ROOMS = {
    FIGHT: {icon: "⚔️", name: "Fight"},
    ELITE: {icon: "💀", name: "Elite pack"},
    TREASURE: {icon: "💰", name: "Treasure"},
    REST: {icon: "🔥", name: "Rest"},
    BOSS: {icon: "👑", name: "Boss"},
    LOCKED_CHEST: {icon: "🔒", name: "Locked chest"},
    TRAP: {icon: "🪤", name: "Trap"},
    GUARD_POST: {icon: "💂", name: "Guard post"}
};
const ROOM_STATES = {CURRENT: "you are here", CLEARED: "cleared", AVAILABLE: "click to enter", LOCKED: "out of reach"};
const DUNGEON_CELL = {width: 300, row: 62, radius: 21, icon: 32, padding: 26};

const state = {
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

const $ = (selector) => document.querySelector(selector);

function el(tag, props = {}, ...children) {
    const node = document.createElement(tag);
    Object.assign(node, props);
    node.append(...children.filter((child) => child !== null && child !== undefined));
    return node;
}

const storage = {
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

class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

async function api(method, path, body) {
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

function decodeToken(token) {
    try {
        const payload = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
        return JSON.parse(atob(payload));
    } catch {
        return null;
    }
}

function show(screen) {
    for (const id of ["auth", "characters", "game"]) {
        $(`#${id}`).hidden = id !== screen;
    }
    $("#session").hidden = screen === "auth";
    $("#session-user").textContent = state.username ? `@${state.username}` : "";
}

async function guarded(action, onError = (error) => log(error.message, "error")) {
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

function setAuthMode(mode) {
    state.authMode = mode;
    for (const tab of document.querySelectorAll("#auth .tab")) {
        tab.classList.toggle("active", tab.dataset.mode === mode);
    }
    $("#auth-submit").textContent = mode === "login" ? "Log in" : "Register";
    $("#auth-form").password.autocomplete = mode === "login" ? "current-password" : "new-password";
    $("#auth-form").password.minLength = mode === "login" ? 1 : 8;
    $("#auth-error").textContent = "";
}

function startSession(token) {
    const claims = decodeToken(token);
    if (!claims || claims.exp * 1000 <= Date.now()) {
        return false;
    }
    state.token = token;
    state.username = claims.username;
    storage.set(TOKEN_KEY, token);
    return true;
}

function logout(message = "") {
    state.token = null;
    state.username = null;
    state.character = null;
    state.encounter = null;
    storage.remove(TOKEN_KEY);
    storage.remove(CHARACTER_KEY);
    setAuthMode("login");
    $("#auth-error").textContent = message;
    show("auth");
}

async function submitAuth(event) {
    event.preventDefault();
    const form = event.target;
    await guarded(async () => {
        const path = state.authMode === "login" ? "/auth/login" : "/auth/register";
        const result = await api("POST", path, {username: form.username.value.trim(), password: form.password.value});
        form.password.value = "";
        startSession(result.accessToken);
        await openCharacters();
    }, (error) => {
        $("#auth-error").textContent = error.message;
    });
}

async function loadClasses() {
    if (!state.classes) {
        state.classes = await api("GET", "/classes");
    }
    return state.classes;
}

function classOf(code) {
    return (state.classes || []).find((view) => view.code === code);
}

function attributeLabel(code) {
    const attribute = ATTRIBUTES.find((candidate) => candidate.key === code.toLowerCase());
    return attribute ? attribute.label : code;
}

function classStats(view) {
    const stats = view.startingStats;
    const attack = stats.magicAttack > stats.physicalAttack ? `MATK ${stats.magicAttack}` : `ATK ${stats.physicalAttack}`;
    return `${stats.maxHp} HP · ${attack} · ${stats.dodgePercent}% dodge`;
}

function renderClassPicker() {
    const current = $("#create-form").querySelector("input[name=characterClass]:checked");
    const picked = current ? current.value : "WARRIOR";
    $("#class-picker").replaceChildren(...state.classes.map((view) => el("label", {className: "class-card"},
        el("input", {type: "radio", name: "characterClass", value: view.code, checked: view.code === picked}),
        el("img", {className: "avatar class-avatar", src: HERO_AVATARS[view.code], alt: ""}),
        el("strong", {textContent: view.name}),
        el("small", {className: "class-main", textContent: `Main: ${attributeLabel(view.mainAttribute)}`}),
        el("small", {className: "muted", textContent: view.description}),
        el("small", {className: "class-stats", textContent: classStats(view)}))));
}

async function openCharacters() {
    storage.remove(CHARACTER_KEY);
    state.character = null;
    state.encounter = null;
    $("#characters-error").textContent = "";
    show("characters");
    const [characters] = await Promise.all([api("GET", "/characters"), loadClasses()]);
    renderClassPicker();
    $("#no-characters").hidden = characters.length > 0;
    $("#character-list").replaceChildren(...characters.map((character) => el("li", {},
        el("button", {type: "button", onclick: () => guarded(() => enterGame(character.id), showCharactersError)},
            el("span", {className: "character-entry"},
                el("img", {className: "avatar list-avatar", src: HERO_AVATARS[character.characterClass], alt: ""}),
                el("span", {className: "character-text"},
                    el("strong", {textContent: character.name}),
                    el("small", {
                        className: "muted",
                        textContent: `${classOf(character.characterClass)?.name || character.characterClass} · level ${character.level}`
                    }))),
            el("span", {className: "muted", textContent: character.location.name})))));
}

function showCharactersError(error) {
    $("#characters-error").textContent = error.message;
}

async function createCharacter(event) {
    event.preventDefault();
    const name = event.target.name.value.trim();
    const picked = event.target.querySelector("input[name=characterClass]:checked");
    const characterClass = picked ? picked.value : "WARRIOR";
    await guarded(async () => {
        const character = await api("POST", "/characters", {name, characterClass});
        await enterGame(character.id);
    }, showCharactersError);
}

async function fetchRun(id) {
    try {
        return await api("GET", `/characters/${id}/dungeon`);
    } catch (error) {
        if (error.status === 404) {
            return null;
        }
        if (error.status === 409) {
            log(error.message, "bad");
            return {name: "Collapsed tunnels", seed: "?", status: "ACTIVE", currentRoom: null, outdated: true,
                bag: {gold: 0, items: []}, layers: []};
        }
        throw error;
    }
}

async function enterGame(id) {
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

async function refreshGame() {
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

function experienceForLevel(level) {
    return 25 * level * (level - 1);
}

function setBar(selector, value, max) {
    const percent = max > 0 ? Math.max(0, Math.min(100, (value / max) * 100)) : 0;
    $(selector).style.width = `${percent}%`;
}

function renderCharacter() {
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

function talentIcon(code, size = "") {
    const fallback = el("span", {
        className: `item-icon talent-icon placeholder ${size}`,
        textContent: TALENT_ICONS[code] || "✨",
        ariaHidden: "true"
    });
    const image = el("img", {
        className: `item-icon talent-icon ${size}`,
        src: `assets/img/skills/${code.toLowerCase()}.webp`,
        alt: "",
        loading: "lazy"
    });
    image.onerror = () => image.replaceWith(fallback);
    return image;
}

function talentText(talent) {
    if (talent.active) {
        const requirement = GEAR_REQUIREMENTS[talent.requires];
        const element = elementRequirement(talent.element);
        return [talent.detail, requirement ? `Needs ${requirement.text}.` : null, element ? `Needs ${element.text}.` : null]
            .filter(Boolean).join(" ");
    }
    const text = PASSIVE_TEXT[talent.effect];
    return text ? text(talent.amount) : "";
}

function learnedSkills() {
    const talents = state.skillTree ? state.skillTree.talents : [];
    return talents.filter((talent) => talent.active && talent.state === "LEARNED");
}

function renderSkills() {
    $("#skills").replaceChildren(...learnedSkills().map((talent, index) => {
        const button = el("button", {
                type: "button",
                className: "skill",
                title: talentText(talent),
                onclick: () => act(talent.code)
            },
            el("span", {className: "skill-title"},
                index < FIRST_ITEM_KEY - 1 ? el("kbd", {textContent: String(index + 1)}) : null,
                talentIcon(talent.code, "small"),
                el("span", {textContent: talent.name})),
            el("small", {textContent: talent.hint || ""}),
            talent.cost ? skillCost(talent.cost) : null);
        button.dataset.code = talent.code;
        button.dataset.cost = talent.cost || 0;
        button.dataset.requires = talent.requires || "";
        button.dataset.element = talent.element || "";
        button.dataset.title = button.title;
        return button;
    }));
    updateSkillLocks();
    markSkillMatchups();
}

function skillBlock(code) {
    const blocker = SKILL_BLOCKERS[code];
    const statuses = state.encounter ? state.encounter.playerStatuses : [];
    return blocker ? statuses.find((status) => status.type === blocker) : null;
}

function skillCost(cost) {
    const type = (state.skillTree?.resource || "").toLowerCase();
    return el("span", {className: `skill-cost ${type}`, textContent: `${cost} ${type}`});
}

function renderResource() {
    const resource = state.encounter ? state.encounter.resource : null;
    $("#resource-meter").hidden = !resource;
    if (!resource) {
        return;
    }
    const type = resource.type.toLowerCase();
    $("#resource-name").textContent = type.charAt(0).toUpperCase() + type.slice(1);
    $("#resource-text").textContent = `${resource.current} / ${resource.max}`;
    $("#resource-bar").className = `fill ${type}`;
    setBar("#resource-bar", resource.current, resource.max);
}

function loadout() {
    const items = state.inventory ? state.inventory.items : [];
    const worn = (slot) => items.find((item) => item.equipped && item.slot === slot);
    const elements = [worn("WEAPON"), worn("OFF_HAND")]
        .flatMap((item) => item?.passives || [])
        .map((passive) => ELEMENT_DAMAGE[passive.effect])
        .filter(Boolean);
    return {
        twoHanded: Boolean(worn("WEAPON")?.twoHanded),
        offHand: worn("OFF_HAND")?.offHandKind || null,
        elements: new Set(elements)
    };
}

function elementRequirement(element) {
    if (!element) {
        return null;
    }
    const name = element.toLowerCase();
    const article = "aeiou".includes(name.charAt(0)) ? "an" : "a";
    return {text: `${article} ${name} weapon or off-hand`, met: (loadout) => loadout.elements.has(element)};
}

function missingGear(requires, element) {
    const current = loadout();
    return [GEAR_REQUIREMENTS[requires], elementRequirement(element)]
        .find((requirement) => requirement && !requirement.met(current)) || null;
}

function updateSkillLocks() {
    const resource = state.encounter ? state.encounter.resource : null;
    const charge = state.encounter ? state.encounter.charge : null;
    for (const button of document.querySelectorAll("#skills .skill")) {
        const block = skillBlock(button.dataset.code);
        const gear = missingGear(button.dataset.requires, button.dataset.element);
        const charging = Boolean(charge) && charge.skill === button.dataset.code;
        const short = !charging && Boolean(resource) && resource.current < Number(button.dataset.cost);
        button.disabled = Boolean(block) || Boolean(gear) || short;
        button.classList.toggle("needs-gear", Boolean(gear));
        button.classList.toggle("charging", charging && !charge.ready);
        button.classList.toggle("charged", charging && charge.ready);
        button.title = gear
            ? `Needs ${gear.text}. Check your gear.`
            : block
            ? `Too sleepy (${block.turns} turn${block.turns === 1 ? "" : "s"})`
            : short
                ? `Not enough ${resource.type.toLowerCase()} (${resource.current} / ${button.dataset.cost})`
                : charging
                    ? (charge.ready ? "Release!" : `Charging ${charge.stage} / ${charge.turns}`)
                    : charge
                        ? `${button.dataset.title} (breaks your charge)`
                        : button.dataset.title;
    }
}

function treePosition(talent, rows) {
    const column = talent.column ?? 2;
    const row = talent.row ?? 5;
    return {x: 10 + column * 20, y: 8 + row * 84 / Math.max(1, rows - 1)};
}

function linkClass(first, second) {
    const learned = [first, second].filter((talent) => talent.state === "LEARNED").length;
    return learned === 2 ? "learned" : learned === 1 ? "open" : "";
}

function rankSummary(talent) {
    const rank = Math.max(talent.rank, 1);
    const next = talent.rankBonuses?.[rank - 1];
    const upcoming = rank < talent.maxRank
        ? ` Next rank: +${talent.rankDamagePercent ?? 10}% damage${next ? `, ${next}` : ""}.`
        : " Max rank.";
    return ` Rank ${rank} / ${talent.maxRank}.${upcoming}`;
}

function renderTree() {
    const tree = state.skillTree;
    if (!tree) {
        return;
    }
    const byCode = new Map(tree.talents.map((talent) => [talent.code, talent]));
    const rows = Math.max(5, ...tree.talents.map((talent) => (talent.row ?? 5) + 1));
    $("#tree").style.setProperty("--tree-rows", rows);
    const inFight = Boolean(state.encounter);
    const points = tree.skillPoints;
    $("#tree-points").textContent = `${points} skill point${points === 1 ? "" : "s"}`;
    $("#tree-hint").textContent = inFight
        ? "No time to study mid-fight. Finish the fight first."
        : points > 0
            ? "Pick a glowing talent next to one you already know."
            : "Level up to earn skill points: one per level.";

    const links = [];
    for (const talent of tree.talents) {
        for (const code of talent.links) {
            const other = byCode.get(code);
            if (other && talent.code < code) {
                const from = treePosition(talent, rows);
                const to = treePosition(other, rows);
                links.push(svg("line", {
                    x1: from.x, y1: from.y, x2: to.x, y2: to.y,
                    class: `tree-link ${linkClass(talent, other)}`,
                    "vector-effect": "non-scaling-stroke"
                }));
            }
        }
    }
    $("#tree-links").replaceChildren(...links);

    const reset = $("#tree-reset");
    const cost = tree.resetCost;
    const affordable = state.character.gold >= cost;
    reset.hidden = cost === 0;
    reset.textContent = `🌀 Forget all (${cost} gold)`;
    reset.disabled = !tree.resetHere || inFight || !affordable;
    reset.title = !tree.resetHere
        ? "Only a safehouse is cozy enough to forget things"
        : inFight
            ? "Not mid-fight"
            : affordable ? "Refunds every skill point" : "Much poor";

    const nodes = tree.talents.map((talent) => {
        const learnable = talent.state === "AVAILABLE" && points > 0 && !inFight;
        const ranked = talent.maxRank > 1;
        const upgradable = ranked && talent.state === "LEARNED" && talent.rank < talent.maxRank && points > 0 && !inFight;
        const rankText = ranked ? rankSummary(talent) : "";
        const node = el("button", {
                type: "button",
                className: `talent ${talent.state}${talent.active ? " active-skill" : " passive"}${learnable || upgradable ? " learnable" : ""}`,
                disabled: !learnable && !upgradable,
                title: `${talent.name}: ${talentText(talent)} (${upgradable ? "click to upgrade" : talent.state.toLowerCase()}).${rankText}`,
                onclick: () => upgradable ? upgradeTalent(talent) : learnTalent(talent)
            },
            talentIcon(talent.code),
            el("span", {className: "talent-name", textContent: talent.name}),
            el("small", {textContent: talent.active ? talent.hint : talentText(talent)}),
            ranked ? rankPips(talent) : null);
        const {x, y} = treePosition(talent, rows);
        node.style.left = `${x}%`;
        node.style.top = `${y}%`;
        return node;
    });
    $("#tree").replaceChildren($("#tree-links"), ...nodes);
}

function openTree() {
    if (!state.skillTree) {
        return;
    }
    renderTree();
    $("#tree-dialog").showModal();
}

function toggleTree() {
    if ($("#tree-dialog").open) {
        $("#tree-dialog").close();
    } else {
        openTree();
    }
}

async function resetTree() {
    const cost = state.skillTree.resetCost;
    if (!confirm(`Forget every talent for ${cost} gold? All skill points come back.`)) {
        return;
    }
    await guarded(async () => {
        state.skillTree = await api("POST", `/characters/${state.character.id}/skill-tree/reset`);
        log(`${state.character.name} naps very hard and forgets everything but Bonk. ${cost} gold well spent.`, "level");
        await refreshGame();
    });
}

async function learnTalent(talent) {
    if (!confirm(`Learn ${talent.name}? ${talentText(talent)}. Skill points can't be refunded.`)) {
        return;
    }
    await guarded(async () => {
        state.skillTree = await api("POST", `/characters/${state.character.id}/skill-tree/learn`, {talent: talent.code});
        log(`${state.character.name} learns ${talent.name}! Much smart.`, "level");
        await refreshGame();
    });
}

function rankPips(talent) {
    const pips = Array.from({length: talent.maxRank}, (_, index) =>
        el("span", {className: `rank-pip${index < talent.rank ? " filled" : ""}`}));
    return el("span", {className: "rank-pips", ariaLabel: `Rank ${talent.rank} of ${talent.maxRank}`}, ...pips);
}

async function upgradeTalent(talent) {
    const next = talent.rank + 1;
    if (!confirm(`Upgrade ${talent.name} to rank ${next}? +15% damage. Skill points can't be refunded.`)) {
        return;
    }
    await guarded(async () => {
        state.skillTree = await api("POST", `/characters/${state.character.id}/skill-tree/upgrade`, {talent: talent.code});
        log(`${state.character.name} practices ${talent.name}: rank ${next}! Much skill.`, "level");
        await refreshGame();
    });
}

function attributeIcon(attribute) {
    const fallback = el("span", {
        className: "item-icon attr-icon placeholder",
        textContent: attribute.icon,
        ariaHidden: "true"
    });
    const image = el("img", {
        className: "item-icon attr-icon",
        src: `assets/img/attributes/${attribute.key}.webp`,
        alt: "",
        loading: "lazy"
    });
    image.onerror = () => image.replaceWith(fallback);
    return image;
}

function pendingTotal() {
    return Object.values(state.pendingPoints).reduce((sum, points) => sum + points, 0);
}

function planPoint(key, delta) {
    state.pendingPoints[key] = Math.max(0, (state.pendingPoints[key] || 0) + delta);
    renderAttributes();
}

function attributeEffect(attribute) {
    const view = classOf(state.character.characterClass);
    return view ? view.attributeEffects[attribute.key.toUpperCase()] : "";
}

function attributeRow(attribute, view, left, inFight) {
    const base = view.baseAttributes[attribute.key];
    const total = view.stats.attributes[attribute.key];
    const bonus = total - base;
    const planned = state.pendingPoints[attribute.key] || 0;
    const main = view.stats.mainAttribute.toLowerCase() === attribute.key;
    const source = bonus > 0 ? `${base} + ${bonus}` : "";
    return el("li", {className: `attr-row${planned ? " planned" : ""}`},
        attributeIcon(attribute),
        el("div", {className: "attr-name"},
            el("strong", {},
                el("span", {textContent: attribute.name}),
                main ? el("span", {className: "attr-main", title: "Main attribute: Doge Coins raise it", textContent: "⭐"}) : null),
            el("small", {className: "muted", textContent: attributeEffect(attribute)})),
        el("div", {className: "attr-value"},
            el("span", {className: "attr-number", textContent: String(total + planned)}),
            planned ? el("span", {className: "attr-plan", textContent: `+${planned}`}) : null,
            source ? el("small", {className: "muted", textContent: source, title: `${base} trained + ${bonus} from gear & talents`}) : null),
        el("div", {className: "attr-buttons"},
            el("button", {
                type: "button", className: "map-button", textContent: "−", title: `Unplan 1 ${attribute.label}`,
                disabled: planned === 0, onclick: () => planPoint(attribute.key, -1)
            }),
            el("button", {
                type: "button", className: "map-button", textContent: "+", title: `Plan 1 ${attribute.label}`,
                disabled: inFight || left <= 0, onclick: () => planPoint(attribute.key, 1)
            })));
}

function combatStatRows(view) {
    const stats = view.stats;
    const luckBonus = Math.floor(stats.attributes.luck / 2);
    return [
        ["HP", view.maxHp, "From vitality, talents and gear"],
        ["ATK", stats.physicalAttack, "Physical damage, for Bonk, Bite and nibbles"],
        ["MATK", stats.magicAttack, "Magic damage, for spells. Ignores armor"],
        ["DEF", stats.physicalDefense, "Blocks physical damage: 1 per 3 STR + armor"],
        ["MDEF", stats.magicDefense, "Blocks magic damage: 1 per 3 INT + gear"],
        ["Dodge", `${stats.dodgePercent}%`, "Chance to dodge a hit: 1% per AGI, max 30%"],
        ["Crit", `${stats.critPercent}%`, "Chance for 1.5x damage: 8% + 1% per LUCK + talents, max 50%"],
        ["Luck", `+${luckBonus}%`, "Extra gold and loot chance from fights"],
        ...gearStatRows(stats)
    ].map(([label, value, title]) => el("div", {title},
        el("dt", {textContent: label}),
        el("dd", {textContent: String(value)})));
}

function gearStatRows(stats) {
    const resistances = stats.resistances || {};
    const elementDamage = stats.elementDamagePercent || {};
    return [
        ["ATK dmg", stats.physicalDamagePercent, "Extra physical damage from gear and talents"],
        ["MATK dmg", stats.magicDamagePercent, "Extra magic damage from gear and talents"],
        ...ELEMENTS.map((element) => [`${element.icon} dmg`, elementDamage[element.key],
            `Extra ${element.name.toLowerCase()} damage from gear`]),
        ...ELEMENTS.map((element) => [`${element.icon} res`, resistances[element.key],
            `Takes less ${element.name.toLowerCase()} damage`])
    ].filter(([, value]) => value)
        .map(([label, value, title]) => [label, `${value > 0 ? "+" : ""}${value}%`, title]);
}

function renderAttributes() {
    const view = state.attributes;
    if (!view) {
        return;
    }
    const inFight = Boolean(state.encounter);
    const planned = pendingTotal();
    const left = view.stats.attributePoints - planned;
    $("#attr-points").textContent = `${left} attribute point${left === 1 ? "" : "s"}`;
    $("#attr-hint").textContent = inFight
        ? "No time to train mid-fight. Finish the fight first."
        : view.stats.attributePoints > 0
            ? "Plan points with +, then Train. Taking them back costs gold in a safehouse."
            : "Level up to earn attribute points: two per level.";
    $("#attr-list").replaceChildren(...ATTRIBUTES.map((attribute) => attributeRow(attribute, view, left, inFight)));
    $("#attr-clear").hidden = planned === 0;
    $("#attr-train").disabled = planned === 0 || inFight;
    $("#attr-train").textContent = planned ? `Train (${planned})` : "Train";
    $("#combat-stats").replaceChildren(...combatStatRows(view));

    const reset = $("#attr-reset");
    const cost = view.resetCost;
    const affordable = state.character.gold >= cost;
    reset.hidden = cost === 0;
    reset.textContent = `🌀 Untrain all (${cost} gold)`;
    reset.disabled = !view.resetHere || inFight || !affordable;
    reset.title = !view.resetHere
        ? "Only a safehouse is cozy enough to forget workouts"
        : inFight
            ? "Not mid-fight"
            : affordable ? "Refunds every attribute point" : "Much poor";
}

function openAttributes() {
    if (!state.attributes) {
        return;
    }
    renderAttributes();
    $("#attr-dialog").showModal();
}

function toggleAttributes() {
    if ($("#attr-dialog").open) {
        $("#attr-dialog").close();
    } else {
        openAttributes();
    }
}

async function trainAttributes() {
    const plan = {...state.pendingPoints};
    const gains = ATTRIBUTES.filter((attribute) => plan[attribute.key] > 0)
        .map((attribute) => `+${plan[attribute.key]} ${attribute.label}`);
    await guarded(async () => {
        state.attributes = await api("POST", `/characters/${state.character.id}/attributes/allocate`, plan);
        state.pendingPoints = {};
        log(`${state.character.name} trains hard: ${gains.join(", ")}. Much gains!`, "level");
        await refreshGame();
    });
}

async function resetAttributes() {
    const cost = state.attributes.resetCost;
    if (!confirm(`Untrain every attribute point for ${cost} gold? All points come back, Doge Coins stay.`)) {
        return;
    }
    await guarded(async () => {
        state.attributes = await api("POST", `/characters/${state.character.id}/attributes/reset`);
        state.pendingPoints = {};
        log(`${state.character.name} skips the gym for a week and gets every point back. ${cost} gold well spent.`, "level");
        await refreshGame();
    });
}

function legendaryWeapon() {
    const items = state.inventory ? state.inventory.items : [];
    return items.find((item) => item.equipped && item.slot === "WEAPON" && item.rarity === "LEGENDARY");
}

function renderHeroAvatar() {
    const characterClass = state.character.characterClass;
    const weapon = LEGENDARY_AVATARS[characterClass] ? legendaryWeapon() : null;
    const avatar = $("#hero-avatar");
    const src = weapon ? LEGENDARY_AVATARS[characterClass] : HERO_AVATARS[characterClass] || HERO_AVATARS.WARRIOR;
    if (avatar.getAttribute("src") !== src) {
        avatar.src = src;
    }
    avatar.alt = state.character.name;
    avatar.title = weapon ? `${state.character.name} wields ${weapon.name}` : state.character.name;
    avatar.classList.toggle("legendary", Boolean(weapon));
    const stageAvatar = $("#stage-hero-avatar");
    if (stageAvatar.getAttribute("src") !== src) {
        stageAvatar.src = src;
    }
    if ($("#walker-avatar").getAttribute("src") !== src) {
        $("#walker-avatar").src = src;
    }
    useWalkSheet(src);
    breathe($("#stage-hero"), state.character.hp, state.character.maxHp, false);
}

function breathe(host, hp, maxHp, boss) {
    if (!host) {
        return;
    }
    const winded = hp > 0 && hp < maxHp * WINDED_BELOW;
    host.style.setProperty("--breath-time", `${winded ? BREATH.winded : boss ? BREATH.boss : BREATH.normal}s`);
    host.style.setProperty("--breath-amp", boss ? "1.05" : "1.035");
    if (!host.style.getPropertyValue("--breath-delay")) {
        host.style.setProperty("--breath-delay", `-${(Math.random() * BREATH.normal).toFixed(2)}s`);
    }
}

function facing(actor, target) {
    const from = fxPoint(actor);
    const to = fxPoint(target);
    return from && to && to.x < from.x ? -1 : 1;
}

function knockBack(target, attacker, critical) {
    const avatar = fighter(target)?.querySelector(".avatar");
    if (!avatar || REDUCED_MOTION.matches) {
        return;
    }
    const away = attacker === undefined || attacker === target ? 0 : -facing(target, attacker);
    const shadow = "drop-shadow(0 6px 4px rgba(0, 0, 0, 0.45))";
    const flash = critical
        ? `brightness(1.4) sepia(1) saturate(6) hue-rotate(-35deg) ${shadow}`
        : `brightness(2.4) ${shadow}`;
    const heft = target === PLAYER ? 1 : ENEMY_SCALE[state.encounter?.enemies[target]?.code] || 1;
    const push = (critical ? 18 : 9) * (away || 1) / heft;
    avatar.animate([
        {transform: "none", filter: flash},
        {transform: `translateX(${push}px) skewX(${-push / 2}deg) scale(0.94, 1.04)`, filter: flash, offset: 0.2},
        {transform: `translateX(${push * 0.4}px)`, offset: 0.55},
        {transform: "none"}
    ], {duration: critical ? 460 : 320, easing: "ease-out"});
}

function setActing(position) {
    document.querySelectorAll("#stage .acting").forEach((node) => node.classList.remove("acting"));
    fighter(position)?.classList.add("acting");
}

function fall(position) {
    const host = fighter(position);
    const avatar = host?.querySelector(".avatar");
    const at = fxPoint(position);
    if (!avatar || !at || REDUCED_MOTION.matches) {
        return;
    }
    const tip = position === PLAYER ? -90 : 90;
    avatar.animate([
        {transform: "none", opacity: 1},
        {transform: `translateY(-12px) rotate(${-tip / 10}deg)`, opacity: 1, offset: 0.25},
        {transform: `rotate(${tip}deg)`, opacity: 0.45}
    ], {duration: 600, easing: "cubic-bezier(0.5, 0, 0.9, 0.6)"});
    setTimeout(() => spawnFx("effects/dust_dash", "💨", {x: at.x, y: at.y + at.size * 0.35}, at.size * 0.7, [
        {transform: `scaleX(${position === PLAYER ? -1 : 1}) scale(0.4)`, opacity: 0.9},
        {transform: `scaleX(${position === PLAYER ? -1 : 1}) scale(1.2)`, opacity: 0}
    ], {duration: 500}), 420);
}

function itemIcon(item, size = "") {
    const fallback = el("span", {
        className: `item-icon placeholder rarity-border-${item.rarity} ${size}`,
        textContent: ITEM_FALLBACK_ICONS[item.slot || item.effect || "MATERIAL"] || "❔",
        ariaHidden: "true"
    });
    const image = el("img", {
        className: `item-icon rarity-border-${item.rarity} ${size}`,
        src: `assets/img/items/${item.code.toLowerCase()}.webp`,
        alt: "",
        loading: "lazy"
    });
    image.onerror = () => image.replaceWith(fallback);
    return image;
}

function initials(name) {
    return name.split(/\s+/).filter((word) => /^[A-Z]/.test(word)).map((word) => word[0]).join("").slice(0, 2) || "?";
}

function enemyAvatar(enemy) {
    const base = `assets/img/enemies/${enemy.code.toLowerCase()}`;
    const sources = enemy.phase > 1 ? [`${base}_phase${enemy.phase}.webp`, `${base}.webp`] : [`${base}.webp`];
    const fallback = el("span", {className: "avatar enemy-avatar placeholder", textContent: initials(enemy.name)});
    const image = el("img", {className: "avatar enemy-avatar", src: sources[0], alt: ""});
    image.onerror = () => {
        sources.shift();
        if (sources.length) {
            image.src = sources[0];
        } else {
            image.replaceWith(fallback);
        }
    };
    return image;
}

function renderLocation() {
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

function renderScene() {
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

function placeSpot(button, {x, y}) {
    button.style.left = `clamp(var(--safe-left, 0%), ${x}%, var(--safe-right, 100%))`;
    button.style.top = `clamp(var(--safe-top, 0%), ${y}%, var(--safe-bottom, 100%))`;
}

const SCENE_WIDTH = 1280;
const SHARPNESS = new ResizeObserver((entries) => entries.forEach((entry) => fitRendering(entry.target)));

function fitRendering(image) {
    if (!image.isConnected) {
        SHARPNESS.unobserve(image);
        return;
    }
    image.classList.toggle("enlarged", image.naturalWidth > 0 && image.clientWidth > image.naturalWidth);
}

function watchRendering(image) {
    if (image instanceof HTMLImageElement) {
        fitRendering(image);
        SHARPNESS.observe(image);
    }
}

function updateSafeArea() {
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

function featureSpot(feature, blocked, location) {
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

const QUEST_MARKERS = {
    OFFER: {symbol: "!", label: "has a quest for you"},
    TURN_IN: {symbol: "?", label: "is waiting for your report"}
};

function npcSpot(npc, blocked) {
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

async function talkTo(npc) {
    await guarded(async () => {
        const view = await api("POST", `/characters/${state.character.id}/npcs/${npc}/talk`);
        const dialog = $("#talk-dialog");
        if (!dialog.open) {
            dialog.showModal();
        }
        showDialogue(view);
    });
}

async function answerNpc(view, choice) {
    await guarded(async () => {
        const next = await api("POST", `/characters/${state.character.id}/npcs/${view.npc}/answer`,
            {node: view.node, choice: choice.index});
        next.log.forEach((line) => log(line));
        if (next.log.length) {
            await refreshGame();
        }
        if (next.node) {
            showDialogue(next);
        } else {
            $("#talk-dialog").close();
        }
    });
}

function showDialogue(view) {
    const close = () => $("#talk-dialog").close();
    $("#talk-portrait").src = `assets/img/npc/${view.npc.toLowerCase()}_portrait.webp`;
    $("#talk-name").textContent = view.name;
    const answers = view.ended
        ? [{text: "Leave", onclick: close}]
        : view.choices.map((choice) => ({text: choice.text, onclick: () => answerNpc(view, choice)}));
    $("#talk-choices").replaceChildren(...answers.map((answer, index) => el("li", {},
        el("button", {type: "button", className: "talk-choice", onclick: answer.onclick},
            el("span", {className: "talk-key", textContent: `${index + 1}.`}),
            el("span", {textContent: answer.text})))));
    typeLine($("#talk-line"), view.line, $("#talk-choices"));
}

function typeLine(target, text, after) {
    clearInterval(state.typing);
    const segments = text.split(/(\*[^*]+\*)/).filter(Boolean).map((part) => {
        const emote = part.length > 2 && part.startsWith("*") && part.endsWith("*");
        return {node: el(emote ? "em" : "span"), text: emote ? part.slice(1, -1) : part};
    });
    target.replaceChildren(...segments.map((segment) => segment.node));
    const dialog = target.closest("dialog");
    const finish = () => {
        clearInterval(state.typing);
        state.typing = null;
        segments.forEach((segment) => {
            segment.node.textContent = segment.text;
        });
        dialog.classList.remove("speaking");
        after.hidden = false;
    };
    target.onclick = finish;
    if (REDUCED_MOTION.matches) {
        finish();
        return;
    }
    after.hidden = true;
    dialog.classList.add("speaking");
    let index = 0;
    let shown = 0;
    state.typing = setInterval(() => {
        const segment = segments[index];
        if (!segment) {
            finish();
            return;
        }
        shown++;
        segment.node.textContent = segment.text.slice(0, shown);
        if (shown >= segment.text.length) {
            index++;
            shown = 0;
        }
    }, TYPE_DELAY);
}

function focusPanel(panel) {
    openDrawer(panel);
    replay($(".drawer-card"), "spotlight");
}

function currentPanel() {
    return ["inventory", "quests", "shop", "workbench", "healer"].find((panel) => !$(`#${panel}`).hidden);
}

function openDrawer(panel) {
    showPanel(panel);
    $("#drawer").hidden = false;
    $("#drawer-backdrop").hidden = false;
    syncQuickActions();
}

function closeDrawer() {
    if ($("#drawer").hidden) {
        return;
    }
    $("#drawer").hidden = true;
    $("#drawer-backdrop").hidden = true;
    syncQuickActions();
}

function drawerTitle(panel) {
    const location = state.character?.location;
    return {
        inventory: "🎒 Inventory",
        quests: "📜 Quests",
        shop: `🏪 ${location?.shopkeeper || "Shopkeeper Doge"}`,
        workbench: "🔨 Workbench",
        healer: "🍵 Monk Doge"
    }[panel] || "";
}

function toggleDrawer(panel) {
    if (!$("#drawer").hidden && currentPanel() === panel) {
        closeDrawer();
    } else {
        openDrawer(panel);
    }
}

function syncQuickActions() {
    const open = !$("#drawer").hidden;
    const panel = currentPanel();
    for (const button of document.querySelectorAll(".quick-action[data-panel]")) {
        const active = open && button.dataset.panel === panel;
        button.classList.toggle("active", active);
        button.setAttribute("aria-pressed", String(active));
    }
}

function toggleLog(open = !$("#log-panel").classList.contains("open")) {
    $("#log-panel").classList.toggle("open", open);
    $("#log-toggle").setAttribute("aria-expanded", String(open));
    $("#log").scrollTop = $("#log").scrollHeight;
}

function focusEntrance() {
    if (!dungeonHere() || state.run) {
        return;
    }
    renderEntrance();
    closeDrawer();
    const dialog = $("#entrance-dialog");
    if (!dialog.open) {
        dialog.showModal();
    }
    const submit = $("#entrance-submit");
    (submit.disabled ? $("#entrance-seed") : submit).focus({preventScroll: true});
}

function sceneHue(code) {
    let hash = 0;
    for (const char of code) {
        hash = (hash * 31 + char.charCodeAt(0)) % 360;
    }
    return String(hash);
}

function exitHotspot(exit, blocked) {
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

const GROUND_TOP = 50;
const WALK_PACE = 1.7;
const WALKER_HOME = {x: 30, y: 88};
const PERSPECTIVE = [40, 0.7, 95, 1.35];
const WALKER_HEIGHT = 0.19;
const OPPOSITE = {NORTH: "SOUTH", SOUTH: "NORTH", EAST: "WEST", WEST: "EAST", UP: "DOWN", DOWN: "UP"};
const walker = {x: WALKER_HOME.x, y: WALKER_HOME.y, animation: null, token: 0, sheet: null};

function between(value, low, high) {
    return Math.min(high, Math.max(low, value));
}

function sceneGraph() {
    return state.run || !state.character ? null : SCENE_PATHS[state.character.location.code] || null;
}

function groundPoint({x, y}) {
    const view = state.view || {left: 5, right: 95, floor: 96};
    const top = sceneGraph() ? 0 : GROUND_TOP;
    return {x: between(x, view.left + 3, view.right - 3), y: between(y, top, view.floor)};
}

function walkerDepth(y) {
    const graph = sceneGraph();
    const [farY, farScale, nearY, nearScale] = graph?.perspective || PERSPECTIVE;
    const depth = farScale + (nearScale - farScale) * (y - farY) / (nearY - farY);
    return between(depth, Math.min(farScale, 0.6), nearScale) * (graph?.scale || 1);
}

function walkerFrame({x, y}, extra = {}) {
    return {left: `${x}%`, top: `${y}%`, scale: String(walkerDepth(y).toFixed(3)), opacity: "1", ...extra};
}

function placeWalker(point) {
    walker.animation?.cancel();
    walker.animation = null;
    walker.token++;
    Object.assign(walker, groundPoint(point));
    const node = $("#walker");
    Object.assign(node.style, walkerFrame(walker));
    node.classList.remove("walking");
}

function walkerNow() {
    const node = $("#walker");
    if (!walker.animation) {
        return {x: walker.x, y: walker.y};
    }
    const box = $("#scene").getBoundingClientRect();
    const style = getComputedStyle(node);
    return {x: parseFloat(style.left) / box.width * 100, y: parseFloat(style.top) / box.height * 100};
}

function sceneDistance(from, to) {
    return Math.hypot((to.x - from.x) * 16, (to.y - from.y) * 9);
}

function graphPoint(graph, name) {
    const [x, y] = graph.nodes[name];
    return {x, y};
}

function onGraph(graph, point) {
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

function graphRoute(graph, from, to) {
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

async function walkLeg(node, from, to, token, fromExtra = {}, toExtra = {}, least = 0) {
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

async function walkTo(point) {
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

async function approach(point, action) {
    if (state.encounter || state.run) {
        return action();
    }
    if (await walkTo(point)) {
        return action();
    }
}

function standSpot(key, position) {
    const graph = sceneGraph();
    const node = graph?.spots?.[key];
    return node ? graphPoint(graph, node) : besideSpot(position);
}

function beyondEdge(side, point) {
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

function fadeExtra(side, point) {
    return side === "NORTH" ? {opacity: "0", scale: String((walkerDepth(point.y) * 0.75).toFixed(3))} : {opacity: "0"};
}

async function leaveScene(side) {
    const node = $("#walker");
    if (REDUCED_MOTION.matches || node.offsetParent === null) {
        return;
    }
    const from = walkerNow();
    const token = ++walker.token;
    node.classList.add("walking");
    await walkLeg(node, from, beyondEdge(side, from), token, {}, fadeExtra(side, from), 320);
}

function besideSpot(position) {
    if (sceneGraph()) {
        return position;
    }
    const side = walker.x < position.x ? -7 : 7;
    return {x: position.x + side, y: position.y + 10};
}

function exitPoint(exit) {
    return exit.position || EXIT_SPOTS[exit.direction];
}

function goThrough(direction) {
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

function nearestNode(graph, point) {
    return Object.keys(graph.nodes).reduce((low, next) =>
        sceneDistance(point, graphPoint(graph, next)) < sceneDistance(point, graphPoint(graph, low)) ? next : low);
}

function homeSpot() {
    const graph = sceneGraph();
    if (!graph) {
        return WALKER_HOME;
    }
    return graphPoint(graph, graph.home || nearestNode(graph, WALKER_HOME));
}

function arrivalSpot(location) {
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

function walkOnScene(event) {
    if (state.encounter || event.button !== 0 || (event.target !== event.currentTarget && event.target.id !== "scene-exits")) {
        return;
    }
    const box = event.currentTarget.getBoundingClientRect();
    walkTo({x: (event.clientX - box.left) / box.width * 100, y: (event.clientY - box.top) / box.height * 100});
}

function drawScenePaths() {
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

function useWalkSheet(src) {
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

function applyStageSpots(code) {
    const spots = {...STAGE_SPOTS.DEFAULT, ...STAGE_SPOTS[code]};
    const scene = $("#scene");
    scene.style.setProperty("--hero-x", `${spots.hero.x}%`);
    scene.style.setProperty("--hero-y", `${spots.hero.y}%`);
    scene.style.setProperty("--foes-x", `${spots.foes.x}%`);
    scene.style.setProperty("--foes-y", `${spots.foes.y}%`);
}

function pickScenePoint(event) {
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

function dungeonHere() {
    return state.dungeons.find((dungeon) => dungeon.entranceCode === state.character.location.code);
}

function entranceIcon(dungeon) {
    return `assets/img/dungeons/${dungeon.code.toLowerCase()}_entrance.webp`;
}

function renderEntrance() {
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

function logDungeonHint() {
    const dungeon = dungeonHere();
    if (dungeon && !state.run) {
        log(`A dark passage here leads down to ${dungeon.name}.`, "system");
    }
}

function dungeonBadges(locations, center, here) {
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

function currentRoom(run) {
    return run.layers.flat().find((room) => room.id === run.currentRoom);
}

function canLeaveWithBag(run) {
    const room = run.currentRoom ? currentRoom(run) : null;
    return run.outdated || !room || room.type === "REST";
}

function renderDungeon() {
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

function renderCombatScene() {
    const type = fightRoomType();
    const combat = $("#combat");
    combat.classList.toggle("in-dungeon", Boolean(type));
    combat.classList.toggle("elite-fight", type === "ELITE");
    combat.classList.toggle("boss-fight", type === "BOSS");
}

function drawDungeon(element, run) {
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

function roomIcon(type, x, y, size) {
    const image = svg("image", {
        href: `assets/img/rooms/${type.toLowerCase()}.webp`,
        x: x - size / 2, y: y - size / 2, width: size, height: size
    });
    image.addEventListener("error", () => image.replaceWith(svg("text", {x, y}, ROOMS[type].icon)));
    return image;
}

function fightRoomType() {
    if (!state.run || !state.encounter || !state.run.currentRoom) {
        return null;
    }
    const room = currentRoom(state.run);
    return room ? room.type : null;
}

async function startDungeon(event) {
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

async function enterRoom(roomId) {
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

async function leaveDungeon() {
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

async function copySeed() {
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

function svg(tag, attributes = {}, ...children) {
    const node = document.createElementNS(SVG_NS, tag);
    for (const [name, value] of Object.entries(attributes)) {
        node.setAttribute(name, value);
    }
    node.append(...children);
    return node;
}

function mapLabel(name) {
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

function floorName(floor) {
    return floor === 0 ? "Ground" : floor > 0 ? `Floor +${floor}` : `Floor −${-floor}`;
}

function renderMap() {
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

function showMapFloor(floor) {
    if (!state.map.locations.some((location) => location.floor === floor && location.discovered)) {
        return;
    }
    state.mapFloor = floor;
    renderMap();
}

function openFullMap() {
    if (!state.map) {
        return;
    }
    state.mapFloor = null;
    $("#map-dialog").showModal();
    renderMap();
}

function drawMap(element, view) {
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

const MAP_MARKERS = {
    QUEST_TURN_IN: {icon: "❓", title: "Someone is waiting for your report"},
    QUEST_OFFER: {icon: "❗", title: "Someone has a quest for you"},
    SHOP: {icon: "🏪", title: "Shop"},
    HEALER: {icon: "🍵", title: "Healer"},
    WORKBENCH: {icon: "🔨", title: "Workbench"}
};

function mapTile(location, box, defs, id, mini) {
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

function enemyNames(encounter) {
    return encounter.enemies.filter((enemy) => enemy.hp > 0).map((enemy) => enemy.name).join(" and ");
}

function setEncounter(encounter) {
    const previousId = state.encounter?.id;
    state.encounter = encounter && encounter.status === "PLAYER_TURN" ? encounter : null;
    $("#combat").hidden = !state.encounter;
    $("#game").classList.toggle("fighting", Boolean(state.encounter));
    if (state.encounter) {
        const alive = state.encounter.enemies.filter((enemy) => enemy.hp > 0);
        if (!alive.some((enemy) => enemy.position === state.target)) {
            state.target = alive.length ? alive[0].position : null;
        }
        renderEnemies();
        renderCombatItems();
        preloadEnemies(state.encounter);
    } else {
        state.target = null;
        renderAuras($("#stage-hero"), []);
    }
    renderResource();
    renderLocation();
    for (const button of document.querySelectorAll("#inventory .item-actions button")) {
        button.disabled = Boolean(state.encounter) || button.classList.contains("locked");
    }
    if ($("#tree-dialog").open) {
        renderTree();
    }
    if ($("#attr-dialog").open) {
        renderAttributes();
    }
    renderDungeon();
    renderCombatScene();
    if (state.encounter) {
        setActing(PLAYER);
    }
    if (state.encounter && state.encounter.id !== previousId) {
        requestAnimationFrame(playEntrance);
    }
}

function playEntrance() {
    if (REDUCED_MOTION.matches || !state.encounter) {
        return;
    }
    const width = $("#scene").getBoundingClientRect().width;
    $("#stage-hero").animate([
        {transform: `translateX(${-width * 0.12}px)`, opacity: 0},
        {transform: "none", opacity: 1}
    ], {duration: 380, easing: "ease-out"});
    state.encounter.enemies.forEach((enemy, index) => {
        const item = document.querySelector(`#enemies li[data-position="${enemy.position}"]`);
        if (!item) {
            return;
        }
        const delay = 120 + index * 160;
        if ((ENEMY_SCALE[enemy.code] || 1) >= 1.35) {
            item.animate([
                {transform: `translateY(${-width * 0.45}px)`, opacity: 0},
                {transform: `translateY(${-width * 0.45}px)`, opacity: 1, offset: 0.05},
                {transform: "none", opacity: 1}
            ], {duration: 520, delay, easing: "cubic-bezier(0.55, 0, 1, 0.45)", fill: "backwards"});
            setTimeout(() => {
                replay($("#scene"), "quake");
                const at = fxPoint(enemy.position);
                if (at) {
                    [-1, 1].forEach((side) => spawnFx("effects/dust_dash", "💨",
                        {x: at.x + side * at.size * 0.35, y: at.y + at.size * 0.4}, at.size * 0.6, [
                            {transform: `scaleX(${side}) scale(0.4)`, opacity: 0.9},
                            {transform: `scaleX(${side}) scale(1.2)`, opacity: 0}
                        ], {duration: 500}));
                }
            }, delay + 520);
        } else {
            item.animate([
                {transform: `translateX(${width * 0.35}px)`, opacity: 0},
                {transform: "translateX(-6px)", opacity: 1, offset: 0.8},
                {transform: "none", opacity: 1}
            ], {duration: 480, delay, easing: "ease-out", fill: "backwards"});
        }
    });
}

async function celebrate(result) {
    if (REDUCED_MOTION.matches) {
        return;
    }
    const exp = result.log.reduce((sum, line) => sum + Number(/ gains (d+) EXP/.exec(line)?.[1] || 0), 0);
    const at = fxPoint(PLAYER);
    $("#stage-hero-avatar").animate([
        {transform: "none"},
        {transform: "translateY(-12%) scale(0.98, 1.03)", offset: 0.35},
        {transform: "scale(1.03, 0.97)", offset: 0.7},
        {transform: "none"}
    ], {duration: 700, easing: "ease-in-out"});
    if (at) {
        const picture = el("img", {src: "assets/img/effects/exp_star.webp", alt: ""});
        picture.onerror = () => picture.replaceWith(el("span", {className: "fx-emoji", textContent: "⭐"}));
        const node = el("div", {className: "fx victory-star"}, picture,
            exp > 0 ? el("span", {className: "victory-exp", textContent: `+${exp} EXP`}) : null);
        Object.assign(node.style, {left: `${at.x}px`, top: `${at.y - at.size * 0.55}px`,
            width: `${at.size * 0.32}px`, fontSize: `${Math.round(at.size * 0.22)}px`});
        $("#stage-fx").append(node);
        node.animate([
            {transform: "translateY(10px) scale(0.6)", opacity: 0},
            {transform: "translateY(-4px) scale(1)", opacity: 1, offset: 0.25},
            {transform: "translateY(-18px) scale(1)", opacity: 1, offset: 0.75},
            {transform: "translateY(-30px) scale(1)", opacity: 0}
        ], {duration: 1400, easing: "ease-out"}).finished.then(() => node.remove(), () => node.remove());
    }
    await pause(1000);
}

function statusBadges(statuses) {
    return statuses.map((status) => {
        const {label, note: describe} = STATUS_ICONS[status.type];
        const note = typeof describe === "function" ? describe(status.power) : describe;
        const lasting = LASTING_STATUSES.includes(status.type);
        const turns = status.turns === 1 ? "1 turn" : `${status.turns} turns`;
        const title = lasting ? `${label}: ${note}` : `${label} for ${turns}${note ? `, ${note}` : ""}`;
        return el("span", {className: `status ${status.type}`, title},
            statusIcon(status.type), lasting ? null : String(status.turns));
    });
}

function renderAuras(host, statuses) {
    if (!host) {
        return;
    }
    host.querySelector(".auras")?.remove();
    statuses.forEach((status) => addAura(host, status.type));
}

function addAura(host, type) {
    if (!host || !(type in AURA_PARTS)) {
        return;
    }
    let layer = host.querySelector(".auras");
    if (!layer) {
        layer = el("div", {className: "auras", ariaHidden: "true"});
        host.append(layer);
    }
    if (layer.querySelector(`.aura-${type.toLowerCase()}`)) {
        return;
    }
    const parts = Array.from({length: AURA_PARTS[type]}, (_, index) => {
        const part = el("span", {className: "aura-part"}, statusIcon(type));
        part.style.setProperty("--i", index);
        return part;
    });
    layer.append(el("div", {className: `aura aura-${type.toLowerCase()}`}, ...parts));
}

function statusIcon(type) {
    const fallback = el("span", {className: "status-icon placeholder", textContent: STATUS_ICONS[type].icon, ariaHidden: "true"});
    const image = el("img", {className: "status-icon", src: `assets/img/statuses/${type.toLowerCase()}.webp`, alt: ""});
    image.onerror = () => image.replaceWith(fallback);
    return image;
}

function renderEnemies() {
    $("#enemies").replaceChildren(...state.encounter.enemies.map(enemyCard));
    markSkillMatchups();
}

function resistanceBadges(resistances) {
    const shown = ELEMENTS.filter((element) => resistances && resistances[element.key]);
    if (!shown.length) {
        return null;
    }
    return el("div", {className: "resists"}, ...shown.map((element) => {
        const value = resistances[element.key];
        const weak = value < 0;
        return el("span", {
            className: `resist ${weak ? "weak" : "strong"}`,
            title: weak
                ? `Weak to ${element.name.toLowerCase()}: takes ${-value}% more ${element.name.toLowerCase()} damage`
                : `Resists ${element.name.toLowerCase()}: takes ${value}% less ${element.name.toLowerCase()} damage`,
            textContent: `${element.icon}${weak ? "▲" : "▼"}${Math.abs(value)}%`
        });
    }));
}

function markSkillMatchups() {
    const target = state.encounter && state.encounter.enemies.find((enemy) => enemy.position === state.target);
    for (const button of document.querySelectorAll("#skills .skill")) {
        const element = (button.dataset.element || "").toLowerCase();
        const value = target && element && target.resistances ? target.resistances[element] || 0 : 0;
        button.classList.toggle("vs-weak", value < 0);
        button.classList.toggle("vs-resist", value > 0);
        let tag = button.querySelector(".skill-vs");
        if (!value) {
            tag?.remove();
            continue;
        }
        if (!tag) {
            tag = el("span", {className: "skill-vs"});
            button.append(tag);
        }
        tag.textContent = value < 0 ? `▲ weak +${-value}%` : `▼ resists ${value}%`;
        tag.title = value < 0 ? `${target.name} takes ${-value}% more from this element`
            : `${target.name} takes ${value}% less from this element`;
    }
}

function enemyCard(enemy) {
    const down = enemy.hp <= 0;
    const bar = el("div", {className: "bar"}, el("div", {className: "fill hp"}));
    bar.firstChild.style.width = `${(enemy.hp / enemy.maxHp) * 100}%`;
    const scale = ENEMY_SCALE[enemy.code];
    const button = el("button", {
            type: "button",
            className: `enemy${enemy.position === state.target ? " selected" : ""}${down ? " down" : ""}${enemy.phase > 1 ? " enraged" : ""}`,
            disabled: down,
            title: down ? `${enemy.name} is already bonked` : `Target ${enemy.name}`,
            onclick: () => {
                state.target = enemy.position;
                renderEnemies();
            }
        },
        el("div", {className: "enemy-body"},
            el("div", {className: "row"},
                el("strong", {textContent: enemy.name}, ...(down ? [] : statusBadges(enemy.statuses))),
                el("span", {className: "enemy-hp", textContent: down ? "down" : `${enemy.hp} / ${enemy.maxHp}`})),
            bar,
            down ? null : resistanceBadges(enemy.resistances)),
        enemyAvatar(enemy));
    if (scale) {
        button.style.setProperty("--enemy-scale", scale);
    }
    if (ENEMY_IDLE[enemy.code]) {
        button.dataset.idle = ENEMY_IDLE[enemy.code];
    }
    breathe(button, enemy.hp, enemy.maxHp, (scale || 1) >= 1.35);
    if (!down) {
        renderAuras(button, enemy.statuses);
    }
    const item = el("li", {}, button);
    item.dataset.position = enemy.position;
    return item;
}

function lineTone(line) {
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

function log(text, tone = lineTone(text)) {
    const list = $("#log");
    list.append(el("li", {className: tone, textContent: text}));
    while (list.children.length > 300) {
        list.firstChild.remove();
    }
    list.scrollTop = list.scrollHeight;
}

async function move(direction) {
    if (!state.character || state.encounter || state.run) {
        return;
    }
    await guarded(async () => {
        const result = await api("POST", `/characters/${state.character.id}/move`, {direction});
        state.arrivedFrom = result.location.code === state.character.location.code ? null : direction;
        state.map = await api("GET", `/characters/${state.character.id}/map`);
        Object.assign(state.character, {location: result.location, hp: result.hp, maxHp: result.maxHp});
        log(result.message, result.encounter ? "bad turn" : "system turn");
        if (!result.encounter) {
            log(result.location.description, "muted");
            logDungeonHint();
        }
        result.log.forEach((line) => log(line, lineTone(line)));
        if (result.log.length) {
            await refreshGame();
        }
        renderCharacter();
        setEncounter(result.encounter);
    });
}

async function travelTo(destination) {
    if (!state.character || state.encounter || state.run) {
        return;
    }
    await guarded(async () => {
        const result = await api("POST", `/characters/${state.character.id}/travel`, {destination});
        state.map = await api("GET", `/characters/${state.character.id}/map`);
        Object.assign(state.character, {location: result.location, hp: result.hp, maxHp: result.maxHp});
        log(result.message, "system turn");
        log(result.location.description, "muted");
        result.log.forEach((line) => log(line, lineTone(line)));
        if (result.log.length) {
            await refreshGame();
        }
        renderCharacter();
        setEncounter(null);
    });
}

async function act(skill) {
    if (!state.encounter || skillBlock(skill)) {
        return;
    }
    const body = {skill};
    if (skill !== "BONKING_SPIN" && state.target !== null) {
        body.target = state.target;
    }
    await guarded(() => playAction(body));
}

async function actWithItem(item) {
    if (!state.encounter) {
        return;
    }
    await guarded(async () => {
        const status = await playAction({item: item.code});
        if (status === "PLAYER_TURN") {
            renderInventory(await api("GET", `/characters/${state.character.id}/inventory`));
        }
    });
}

function pause(ms) {
    const scale = REDUCED_MOTION.matches ? 0.3 : 1;
    return new Promise((resolve) => setTimeout(resolve, ms * scale));
}

function fighter(position) {
    return position === PLAYER
        ? $("#stage-hero")
        : document.querySelector(`#enemies li[data-position="${position}"] .enemy`);
}

function replay(element, className) {
    if (!element) {
        return;
    }
    element.classList.remove(className);
    void element.offsetWidth;
    element.classList.add(className);
    const done = (event) => {
        if (event.target === element) {
            element.classList.remove(className);
            element.removeEventListener("animationend", done);
        }
    };
    element.addEventListener("animationend", done);
}

function animateAvatar(position, className) {
    const host = fighter(position);
    replay(host && host.querySelector(".avatar"), className);
}

function floatText(position, text, kind) {
    const host = fighter(position);
    if (!host) {
        return;
    }
    const node = typeof text === "string"
        ? el("span", {className: `float ${kind}`, textContent: text, ariaHidden: "true"})
        : el("span", {className: `float ${kind}`, ariaHidden: "true"}, text);
    host.append(node);
    setTimeout(() => node.remove(), 1200);
}

function showHp(position, hp) {
    if (position === PLAYER) {
        state.character.hp = hp;
        renderCharacter();
        return;
    }
    const card = fighter(position);
    const enemy = state.encounter.enemies[position];
    if (!card || !enemy) {
        return;
    }
    card.querySelector(".fill").style.width = `${Math.max(0, hp / enemy.maxHp) * 100}%`;
    breathe(card, hp, enemy.maxHp, (ENEMY_SCALE[enemy.code] || 1) >= 1.35);
    card.querySelector(".enemy-hp").textContent = hp > 0 ? `${hp} / ${enemy.maxHp}` : "down";
}

function changeHp(hp, position, delta) {
    const value = Math.max(0, hp.get(position) + delta);
    hp.set(position, value);
    showHp(position, value);
}

function beatTargets(events, index) {
    const {skill, actor} = events[index];
    const targets = [];
    for (const next of events.slice(index + 1)) {
        if (next.type === "SKILL" || next.skill !== skill || next.actor !== actor) {
            break;
        }
        if (FX_TARGET_BEATS.has(next.type) && !targets.includes(next.target)) {
            targets.push(next.target);
        }
    }
    return targets;
}

function fxPoint(position) {
    const avatar = fighter(position)?.querySelector(".avatar");
    if (!avatar) {
        return null;
    }
    const box = avatar.getBoundingClientRect();
    const layer = $("#stage-fx").getBoundingClientRect();
    return {x: box.left + box.width / 2 - layer.left, y: box.top + box.height / 2 - layer.top, size: box.width};
}

function spawnFx(image, fallback, at, size, keyframes, options) {
    const node = el("div", {className: "fx"});
    const picture = el("img", {src: `assets/img/${image}.webp`, alt: ""});
    picture.onerror = () => picture.replaceWith(el("span", {className: "fx-emoji", textContent: fallback}));
    node.append(picture);
    Object.assign(node.style, {left: `${at.x}px`, top: `${at.y}px`, width: `${size}px`, height: `${size}px`,
        fontSize: `${Math.round(size * 0.7)}px`});
    $("#stage-fx").append(node);
    const animation = node.animate(keyframes, {fill: "forwards", easing: "ease-out", ...options});
    animation.finished.then(() => node.remove(), () => node.remove());
    return node;
}

const REACTION_ICONS = {
    SHOCK: "⚡", STEAM: "♨️", MUD: "🟫", MAGMA: "🌋", BLUE_FLAME: "🔵", ISOLATION: "🧱", OVERLOAD: "💥"
};
function castCircle(position, glow) {
    const at = fxPoint(position);
    const avatar = fighter(position)?.querySelector(".avatar");
    if (!at || !avatar) {
        return;
    }
    const ring = el("div", {className: "fx cast-ring"});
    Object.assign(ring.style, {left: `${at.x}px`, top: `${at.y + at.size * 0.42}px`, width: `${at.size * 0.95}px`,
        height: `${at.size * 0.3}px`});
    ring.style.setProperty("--glow", glow);
    $("#stage-fx").append(ring);
    ring.animate([
        {transform: "scale(0.3)", opacity: 0},
        {transform: "scale(1)", opacity: 1, offset: 0.3},
        {transform: "scale(1.08)", opacity: 0}
    ], {duration: 650, easing: "ease-out"}).finished.then(() => ring.remove(), () => ring.remove());
    const shadow = "drop-shadow(0 6px 4px rgba(0, 0, 0, 0.45))";
    avatar.animate([
        {filter: shadow},
        {filter: `drop-shadow(0 0 12px ${glow}) ${shadow}`, offset: 0.4},
        {filter: shadow}
    ], {duration: 650});
}

function afterimages(actor, target, ratio) {
    const avatar = fighter(actor)?.querySelector("img.avatar");
    const from = fxPoint(actor);
    const to = fxPoint(target);
    if (!avatar || !from || !to) {
        return;
    }
    [1, 2, 3].forEach((step) => {
        const ghost = el("img", {className: "fx ghost", src: avatar.currentSrc || avatar.src, alt: ""});
        const t = (step / 4) * ratio;
        Object.assign(ghost.style, {left: `${from.x + (to.x - from.x) * t}px`, top: `${from.y + (to.y - from.y) * t}px`,
            width: `${from.size}px`, height: `${from.size}px`});
        $("#stage-fx").append(ghost);
        ghost.animate([{opacity: 0}, {opacity: 0.45, offset: 0.2}, {opacity: 0}],
            {duration: 320, delay: 60 + step * 45, easing: "ease-out", fill: "backwards"})
            .finished.then(() => ghost.remove(), () => ghost.remove());
    });
}

function dash(actor, target, ratio) {
    const avatar = fighter(actor)?.querySelector(".avatar");
    const from = fxPoint(actor);
    const to = fxPoint(target);
    if (!avatar || !from || !to) {
        animateAvatar(actor, "lunge");
        return;
    }
    const flip = to.x < from.x ? -1 : 1;
    const windUp = `translateX(${-flip * 8}px) rotate(${-flip * 5}deg) scale(0.96, 1.03)`;
    spawnFx("effects/dust_dash", "💨", {x: from.x - flip * from.size * 0.2, y: from.y + from.size * 0.3}, from.size * 0.6, [
        {transform: `scaleX(${flip}) scale(0.5)`, opacity: 0.9},
        {transform: `scaleX(${flip}) scale(1.1)`, opacity: 0}
    ], {duration: 450});
    const step = `translate(${(to.x - from.x) * ratio}px, ${(to.y - from.y) * ratio}px)`;
    avatar.animate([{transform: "none"}, {transform: windUp, offset: 0.25}, {transform: step, offset: 0.55},
        {transform: "none"}], {duration: 400, easing: "ease-in-out"});
}

function equippedWeapon() {
    const items = state.inventory ? state.inventory.items : [];
    return items.find((item) => item.equipped && item.slot === "WEAPON");
}

function swingWeapon(actor, at) {
    const weapon = actor === PLAYER ? equippedWeapon() : null;
    const image = weapon ? `items/${weapon.code.toLowerCase()}` : "effects/bonk";
    const size = at.size * 0.75;
    const node = spawnFx(image, "🏏", {x: at.x - at.size * 0.3, y: at.y - at.size * 0.35}, size, [
        {transform: "rotate(-95deg) scale(0.8)", opacity: 0},
        {transform: "rotate(-70deg) scale(1)", opacity: 1, offset: 0.2},
        {transform: "rotate(35deg) scale(1.05)", opacity: 1, offset: 0.75},
        {transform: "rotate(35deg) scale(1.05)", opacity: 0}
    ], {duration: 360, easing: "cubic-bezier(0.5, 0, 0.75, 0)"});
    node.style.transformOrigin = "20% 80%";
}

function flyFx(image, fallback, from, to, {arc = 0, spin = 0, grow = 1, duration = 320} = {}) {
    const dx = to.x - from.x;
    const dy = to.y - from.y;
    spawnFx(image, fallback, from, from.size * 0.55, [
        {transform: "translate(0, 0) rotate(0) scale(0.6)", opacity: 0},
        {transform: `translate(${dx / 2}px, ${dy / 2 - arc}px) rotate(${spin / 2}deg) scale(${(0.6 + grow) / 2})`, opacity: 1, offset: 0.5},
        {transform: `translate(${dx}px, ${dy}px) rotate(${spin}deg) scale(${grow})`, opacity: 1, offset: 0.9},
        {transform: `translate(${dx}px, ${dy}px) rotate(${spin}deg) scale(${grow})`, opacity: 0}
    ], {duration, easing: "linear"});
}

function popFx(image, fallback, at, keyframes, duration) {
    spawnFx(image, fallback, at, at.size * 0.7, keyframes, {duration});
}

const FX_MOTIONS = {
    burst: [
        {transform: "scale(0.5)", opacity: 0},
        {transform: "scale(1.1)", opacity: 1, offset: 0.4},
        {transform: "scale(1.25)", opacity: 0}
    ],
    rise: [
        {transform: "translateY(10px) scale(0.6)", opacity: 0},
        {transform: "translateY(-8px) scale(1)", opacity: 1, offset: 0.4},
        {transform: "translateY(-36px) scale(1)", opacity: 0}
    ],
    drop: [
        {transform: "translateY(-60px) scale(0.8)", opacity: 0},
        {transform: "translateY(0) scale(1)", opacity: 1, offset: 0.5},
        {transform: "scale(1.2)", opacity: 0}
    ],
    strike: [
        {transform: "translateY(-120%) scaleY(0.4)", opacity: 0},
        {transform: "translateY(0) scaleY(1.1)", opacity: 1, offset: 0.25},
        {transform: "translateY(0) scaleY(1)", opacity: 1, offset: 0.6},
        {transform: "translateY(0) scaleY(1)", opacity: 0}
    ],
    slam: [
        {transform: "translateY(-40px) scale(1.2)", opacity: 0},
        {transform: "translateY(0) scale(1)", opacity: 1, offset: 0.5},
        {transform: "translateY(4px) scale(1.1, 0.8)", opacity: 0}
    ],
    sprout: [
        {transform: "translateY(35%) scaleY(0.2)", opacity: 0},
        {transform: "translateY(0) scaleY(1.15)", opacity: 1, offset: 0.3},
        {transform: "translateY(0) scaleY(1)", opacity: 1, offset: 0.7},
        {transform: "translateY(10%) scaleY(0.8)", opacity: 0}
    ],
    linger: [
        {transform: "scale(0.7)", opacity: 0},
        {transform: "scale(1)", opacity: 1, offset: 0.25},
        {transform: "scale(1.03)", opacity: 1, offset: 0.75},
        {transform: "scale(1.1)", opacity: 0}
    ],
    sweep: [
        {transform: "translateX(-70%) scale(0.8)", opacity: 0},
        {transform: "translateX(0) scale(1)", opacity: 1, offset: 0.5},
        {transform: "translateX(70%) scale(1)", opacity: 0}
    ],
    slash: [
        {transform: "rotate(-25deg) scale(0.6)", opacity: 0},
        {transform: "rotate(0) scale(1.05)", opacity: 1, offset: 0.35},
        {transform: "rotate(8deg) scale(1.1)", opacity: 0}
    ],
    chomp: [
        {transform: "scale(1.5)", opacity: 0},
        {transform: "scale(1)", opacity: 1, offset: 0.5},
        {transform: "scale(1.05, 0.45)", opacity: 1, offset: 0.8},
        {transform: "scale(1.05, 0.45)", opacity: 0}
    ],
    swirl: [
        {transform: "rotate(0) scale(0.4)", opacity: 0},
        {transform: "rotate(120deg) scale(1.1)", opacity: 0.9, offset: 0.4},
        {transform: "rotate(240deg) scale(1.3)", opacity: 0}
    ],
    hover: [
        {transform: "translateY(10px) rotate(-20deg) scale(0.6)", opacity: 0},
        {transform: "translateY(-6px) rotate(10deg) scale(1)", opacity: 1, offset: 0.4},
        {transform: "translateY(-24px) rotate(30deg) scale(1)", opacity: 0}
    ],
    dash: [
        {transform: "translateX(-20px) scale(0.6)", opacity: 0},
        {transform: "translateX(0) scale(1)", opacity: 0.9, offset: 0.4},
        {transform: "translateX(20px) scale(1)", opacity: 0}
    ]
};

function withArt(move, ...art) {
    move.art = art;
    return move;
}

function fxAnchor(point, anchor) {
    const shift = {center: 0, above: -0.5, high: -0.55, feet: 0.3, low: 0.25}[anchor] ?? 0;
    return {x: point.x, y: point.y + point.size * shift, size: point.size};
}

function pop(image, emoji, {on = "target", anchor = "center", motion = "burst", duration = 600, scale = 0.7, delay = 0} = {}) {
    return withArt((move) => {
        const points = {self: [move.from], target: move.to ? [move.to] : [], targets: move.points}[on];
        points.forEach((point, index) => {
            const at = fxAnchor(point, anchor);
            spawnFx(image, emoji, at, at.size * scale, FX_MOTIONS[motion], {duration, delay: delay + index * 70, fill: "both"});
        });
    }, image);
}

function bolt(image, emoji, options = {}) {
    return withArt((move) => {
        if (move.to) {
            flyFx(image, emoji, move.from, move.to, options);
        }
    }, image);
}

function grab(image, emoji, options = {}) {
    return withArt((move) => {
        if (move.to) {
            setTimeout(() => flyFx(image, emoji, move.to, move.from, options), options.after ?? 0);
        }
    }, image);
}

function stream(image, emoji, count, options = {}) {
    return withArt((move) => {
        if (!move.to) {
            return;
        }
        for (let shot = 0; shot < count; shot++) {
            const wobble = (shot - (count - 1) / 2) * move.from.size * 0.12;
            const to = {...move.to, y: move.to.y + wobble};
            setTimeout(() => flyFx(image, emoji, move.from, to, options), shot * 80);
        }
    }, image);
}

function lob(image, emoji, options = {}) {
    return withArt((move) => {
        if (!move.points.length) {
            return;
        }
        const center = {
            x: move.points.reduce((sum, point) => sum + point.x, 0) / move.points.length,
            y: move.points.reduce((sum, point) => sum + point.y, 0) / move.points.length,
            size: move.points[0].size
        };
        flyFx(image, emoji, move.from, center, {arc: move.from.size * 0.7, spin: 540, duration: 380, ...options});
    }, image);
}

function chain(image, emoji) {
    return withArt((move) => {
        const path = [move.from, ...move.points];
        path.slice(1).forEach((point, hop) => setTimeout(() => {
            flyFx(image, emoji, path[hop], point, {grow: 1.2, duration: 200});
        }, hop * 170));
    }, image);
}

function cast() {
    return (move) => {
        castCircle(move.actor, move.glow);
        animateAvatar(move.actor, "lunge");
    };
}

function lunge(ratio) {
    return (move) => move.to ? dash(move.actor, move.targets[0], ratio) : animateAvatar(move.actor, "lunge");
}

function shadows(ratio, times = 1) {
    return (move) => {
        if (!move.to) {
            return;
        }
        for (let time = 0; time < times; time++) {
            setTimeout(() => {
                afterimages(move.actor, move.targets[0], ratio);
                dash(move.actor, move.targets[0], ratio);
            }, time * 260);
        }
    };
}

function swing() {
    return (move) => move.to && swingWeapon(move.actor, move.to);
}

function pose(className) {
    return (move) => animateAvatar(move.actor, className);
}

function shake(className) {
    return () => replay($("#scene"), className);
}

function tint(color) {
    return () => {
        const veil = el("div", {className: "fx-tint"});
        veil.style.setProperty("--tint", color);
        $("#stage-fx").append(veil);
        veil.animate([{opacity: 0}, {opacity: 1, offset: 0.25}, {opacity: 0}], {duration: 650, easing: "ease-out"})
            .finished.then(() => veil.remove(), () => veil.remove());
    };
}

function blink() {
    return withArt((move) => {
        const avatar = fighter(move.actor)?.querySelector(".avatar");
        if (!avatar || !move.to) {
            return;
        }
        const flip = move.to.x < move.from.x ? -1 : 1;
        const behind = `translate(${move.to.x - move.from.x + flip * move.to.size * 0.45}px, ${move.to.y - move.from.y}px) scaleX(-1)`;
        spawnFx("effects/smoke_puff", "💨", fxAnchor(move.from, "low"), move.from.size * 0.8, FX_MOTIONS.burst, {duration: 450});
        setTimeout(() => spawnFx("effects/smoke_puff", "💨", fxAnchor(move.to, "low"), move.to.size * 0.6,
            FX_MOTIONS.burst, {duration: 450}), 140);
        avatar.animate([
            {transform: "none", opacity: 1},
            {transform: "none", opacity: 0, offset: 0.18},
            {transform: behind, opacity: 0, offset: 0.25},
            {transform: behind, opacity: 1, offset: 0.35},
            {transform: behind, opacity: 1, offset: 0.7},
            {transform: behind, opacity: 0, offset: 0.78},
            {transform: "none", opacity: 0, offset: 0.85},
            {transform: "none", opacity: 1}
        ], {duration: 700, easing: "linear"});
    }, "effects/smoke_puff");
}

function spinPath() {
    return withArt((move) => {
        if (!move.points.length) {
            return;
        }
        animateAvatar(move.actor, "wobble");
        const path = [move.from, ...move.points];
        const last = path.at(-1);
        spawnFx("effects/bonking_spin", "🌀", move.from, move.from.size * 0.8, path.map((point, step) => ({
            transform: `translate(${point.x - move.from.x}px, ${point.y - move.from.y}px) rotate(${step * 360}deg)`,
            opacity: step === 0 ? 0 : 1
        })).concat([{transform: `translate(${last.x - move.from.x}px, ${last.y - move.from.y}px) rotate(${path.length * 360}deg)`, opacity: 0}]),
        {duration: 220 + 160 * move.points.length, easing: "linear"});
    }, "effects/bonking_spin");
}

function later(ms, ...moves) {
    return withArt((move) => setTimeout(() => moves.forEach((step) => step(move)), ms),
        ...moves.flatMap((step) => step.art || []));
}

const ELEMENT_HITS = {
    fire: {image: "effects/fire_hit", emoji: "🔥", glow: "#ff9a4a"},
    water: {image: "effects/water_hit", emoji: "💦", glow: "#7fc8ff"},
    earth: {image: "effects/earth_hit", emoji: "🪨", glow: "#c8a36a"},
    lightning: {image: "effects/lightning_hit", emoji: "⚡", glow: "#ffe36a"}
};
const SLASH_HIT = {image: "effects/slash", emoji: "🗡️"};
const CLAW_HIT = {image: "effects/claw_marks", emoji: "🐾"};
const STAB_HIT = {image: "effects/stab", emoji: "🔪"};
const WIND_UP = [pop("effects/wind_up", "⏳", {on: "self", motion: "swirl", duration: 800, scale: 1})];

const SKILL_FX = {
    BONK: {moves: [lunge(0.35), swing()]},
    BITE: {moves: [lunge(0.35), pop("effects/bite", "🦷", {motion: "chomp", duration: 360})]},
    BONKING_SPIN: {moves: [spinPath()]},
    STUNNING_RESPECT: {moves: [lunge(0.35), swing(),
        pop("effects/stunning_respect", "💫", {anchor: "high", motion: "drop", duration: 700})]},
    STONKS: {moves: [lunge(0.35), swing(), pop("effects/stonks", "📈", {anchor: "above", motion: "rise", duration: 800})]},
    BREAKTHROUGH: {moves: [lunge(0.35), swing(), pop("effects/breakthrough", "⛏️", {duration: 650})]},
    RAGE: {glow: "#ff5a3a", moves: [pose("wobble"), tint("rgba(255, 60, 30, 0.22)"),
        pop("effects/rage", "💢", {on: "self", anchor: "above", duration: 700})]},
    DEMOLISHING_STRIKE: {charge: WIND_UP, moves: [lunge(0.5), swing(), shake("quake"),
        pop("effects/demolishing_strike", "💥", {anchor: "low", motion: "slam", duration: 650, scale: 0.9})]},
    REFLECTING: {charge: [pop("effects/reflecting", "🪞", {on: "self", motion: "linger", duration: 900, scale: 0.9})],
        moves: [lunge(0.35), swing(), pop("effects/reflecting", "🪞", {duration: 650})]},
    STAFF_HIT: {glow: "#c9a6ff", hit: {image: "effects/staff_spark", emoji: "✨"}, moves: [lunge(0.3), swing()]},
    FIRE_BREATH: {element: "fire", moves: [cast(), stream("effects/flame", "🔥", 3, {grow: 1.3, duration: 300})]},
    FLAME_CIRCLE: {element: "fire", moves: [cast(), tint("rgba(255, 120, 40, 0.18)"),
        pop("effects/flame_ring", "⭕", {on: "targets", anchor: "feet", motion: "sprout", duration: 800, scale: 1})]},
    WATER_SPLASH: {element: "water", moves: [cast(), bolt("effects/water_orb", "💧", {arc: 20, grow: 1.2, duration: 320})]},
    STORM: {element: "water", moves: [cast(), tint("rgba(60, 90, 160, 0.22)"),
        pop("effects/rain_cloud", "⛈️", {on: "targets", anchor: "above", motion: "linger", duration: 900, scale: 0.9})]},
    EARTH_SPIKE: {element: "earth", moves: [cast(),
        pop("effects/earth_spike", "🪨", {anchor: "low", motion: "sprout", duration: 850, scale: 1.1, delay: 100})]},
    SAND_STORM: {element: "earth", moves: [cast(), tint("rgba(220, 180, 100, 0.25)"),
        pop("effects/sand_wave", "🏜️", {on: "targets", motion: "sweep", duration: 750, scale: 1})]},
    EARTHQUAKE: {element: "earth", charge: WIND_UP, moves: [cast(), shake("quake"),
        pop("effects/ground_crack", "🌋", {on: "targets", anchor: "feet", motion: "linger", duration: 800, scale: 1.1})]},
    THUNDER_STRIKE: {element: "lightning", moves: [cast(), later(120, tint("rgba(255, 236, 140, 0.4)"),
        pop("effects/lightning_bolt", "⚡", {anchor: "high", motion: "strike", duration: 700, scale: 1.3}))]},
    CHAIN_LIGHTNING: {element: "lightning", moves: [cast(), chain("effects/lightning_spark", "⚡")]},
    LIGHTNING_SPEED: {element: "lightning", moves: [cast(),
        pop("effects/lightning_aura", "💨", {on: "self", motion: "linger", duration: 800, scale: 1})]},
    MANA_NAP: {glow: "#9fe6c4", moves: [cast(), pop("effects/mana_nap", "💤", {on: "self", anchor: "above", motion: "rise", duration: 1000})]},
    CLAW_SWIPE: {hit: CLAW_HIT, moves: [shadows(0.45)]},
    DOUBLE_TAP: {hit: SLASH_HIT, moves: [shadows(0.45, 2)]},
    FAST_ATTACK: {hit: SLASH_HIT, moves: [shadows(0.5),
        pop("effects/quick_steps", "💨", {on: "self", anchor: "feet", motion: "dash", duration: 500})]},
    IN_THE_SHADOW: {moves: [pose("wobble"), pop("effects/smoke_puff", "🌑", {on: "self", motion: "swirl", duration: 750, scale: 1.1})]},
    BACKSTAB: {hit: STAB_HIT, moves: [blink()]},
    TOXIC_FLASK: {hit: {image: "effects/poison_cloud", emoji: "☁️"}, moves: [pose("lunge"), lob("effects/toxic_flask", "🧪"),
        later(380, pop("effects/poison_cloud", "🟢", {on: "targets", motion: "linger", duration: 800, scale: 1}))]},
    SHANK: {hit: STAB_HIT, moves: [shadows(0.45)]},
    STEAL: {hit: SLASH_HIT, moves: [shadows(0.45), grab("effects/coins", "🪙", {arc: 30, spin: 360, duration: 360, after: 200})]},
    PARALYZING_DART: {hit: {image: "effects/stunning_respect", emoji: "💫"}, moves: [pose("lunge"),
        bolt("effects/dart", "🎯", {duration: 320})]},
    FLASH_BANG: {moves: [pose("lunge"), lob("effects/flash_bomb", "💣"), later(380, shake("flash"),
        pop("effects/flashing_light", "💥", {on: "targets", duration: 500, scale: 1}))]},
    SNEAKY_STAB: {hit: STAB_HIT, moves: [blink()]},
    FROM_THE_SHADOW: {hit: {image: "effects/shadow_slash", emoji: "🌘"}, moves: [blink(),
        pop("effects/smoke_puff", "🌑", {on: "self", motion: "swirl", duration: 600})]},
    SNEAKY_NIBBLE: {moves: [shadows(0.45)]},
    DOUBLE_NIBBLE: {moves: [shadows(0.45, 2)]},
    TOXIC_DROOL: {moves: [pose("lunge"), bolt("effects/toxic_drool", "🟢", {arc: 40, spin: 200})]},
    FROST_BREATH: {moves: [pose("lunge"), bolt("effects/frost_breath", "❄️", {grow: 1.5, duration: 300})]},
    HEADBUTT: {moves: [lunge(0.6), pop("effects/headbutt", "💨", {on: "self", duration: 380, scale: 1})]},
    BORK_BOLT: {element: "lightning", moves: [cast(), bolt("skills/bork_bolt", "⚡", {duration: 340})]},
    SUCH_FIREBALL: {element: "fire", moves: [cast(), bolt("skills/such_fireball", "🔥", {arc: 30, grow: 1.4, duration: 340})]},
    BRAIN_FREEZE: {glow: "#9fe6ff", hit: {image: "effects/frost_breath", emoji: "🧊"}, moves: [cast(),
        bolt("skills/brain_freeze", "🧊", {spin: 360, duration: 340})]},
    MUCH_ZAP_STORM: {element: "lightning", moves: [cast(),
        pop("skills/much_zap_storm", "🌩️", {on: "targets", anchor: "above", motion: "drop", duration: 420})]},
    FLASHING_LIGHT: {moves: [pose("lunge"), shake("flash"),
        pop("effects/flashing_light", "📸", {on: "self", anchor: "above", duration: 420})]},
    FAME: {moves: [pose("wobble"), pop("effects/fame", "🤳", {on: "self", anchor: "high", motion: "rise", duration: 800})]},
    FLEX: {moves: [pose("wobble"), pop("effects/flex", "💪", {on: "self", anchor: "above", duration: 700})]},
    PROTEIN_SHAKE: {moves: [pose("wobble"), pop("effects/protein_shake", "🥤", {on: "self", anchor: "above", motion: "hover", duration: 750})]},
    LEG_DAY_STOMP: {moves: [lunge(0.5), shake("quake"),
        pop("effects/leg_day_stomp", "🦵", {anchor: "low", motion: "drop", duration: 450})]},
    QUICK_STEPS: {moves: [pose("dodge"), pop("effects/quick_steps", "💨", {on: "self", anchor: "feet", motion: "dash", duration: 500})]},
    CARNET_TOSS: {moves: [pose("lunge"), bolt("effects/carnet_toss", "🎫", {arc: 30, spin: 720, duration: 360})]},
    RAISE_DEAD: {glow: "#9a6bff", moves: [cast(), tint("rgba(50, 15, 80, 0.35)"),
        pop("effects/raise_dead", "💀", {on: "self", anchor: "feet", motion: "linger", duration: 900, scale: 1.1})]},
    BONE_BONK: {moves: [lunge(0.4), pop("effects/bone_club", "🦴", {anchor: "high", motion: "slash", duration: 420, scale: 0.8})]},
    WRIST_TOSS: {moves: [pose("lunge"), bolt("effects/wrist_bone", "🦴", {arc: 40, spin: 720, duration: 380})]},
    HAMMERFIST: {moves: [lunge(0.5), shake("quake"),
        pop("effects/hammerfist", "👊", {anchor: "above", motion: "slam", duration: 450})]}
};

function skillFx(skill) {
    const fx = SKILL_FX[skill];
    if (!fx) {
        return null;
    }
    const element = ELEMENT_HITS[fx.element];
    return {...fx, glow: fx.glow || element?.glow || "#c9a6ff", hit: fx.hit || element};
}

function skillArt(skill) {
    const fx = skillFx(skill);
    return fx ? [...fx.moves, ...(fx.charge || [])].flatMap((step) => step.art || []).concat(fx.hit ? [fx.hit.image] : []) : [];
}

const PRELOADED = new Set();

function preload(paths) {
    paths.filter((path) => !PRELOADED.has(path)).forEach((path) => {
        PRELOADED.add(path);
        new Image().src = `assets/img/${path}.webp`;
    });
}

function preloadBattleArt() {
    const idle = window.requestIdleCallback || ((task) => setTimeout(task, 300));
    idle(() => preload([...Object.keys(SKILL_FX).flatMap(skillArt), "effects/impact", "effects/crit", "effects/dust_dash",
        ...Object.keys(REACTION_ICONS).map((reaction) => `effects/${reaction.toLowerCase()}`), ...WIND_UP.flatMap((step) => step.art)]));
}

function preloadEnemies(encounter) {
    preload(encounter.enemies.flatMap((enemy) => {
        const code = enemy.code.toLowerCase();
        const poses = Object.values(ENEMY_POSES[enemy.code] || {});
        const phased = poses.some((pose) => pose.includes("phase2"));
        return [`enemies/${code}`, ...(phased ? [`enemies/${code}_phase2`] : []), ...poses.map((pose) => `animations/${pose}`)];
    }));
}

function moveContext(actor, targets, glow) {
    return {actor, targets, glow, from: fxPoint(actor), points: targets.map(fxPoint).filter(Boolean),
        get to() { return this.points[0]; }};
}

function playSkillFx(event, targets) {
    const {skill, actor} = event;
    const fx = skillFx(skill);
    const move = moveContext(actor, targets, fx?.glow);
    if (REDUCED_MOTION.matches || !move.from) {
        animateAvatar(actor, "lunge");
        return;
    }
    if (fx) {
        fx.moves.forEach((step) => step(move));
        return;
    }
    animateAvatar(actor, "lunge");
    if (actor === PLAYER && skill) {
        spawnFx(`items/${skill.toLowerCase()}`, "✨", fxAnchor(move.from, "high"), move.from.size * 0.7,
            FX_MOTIONS.rise, {duration: 700});
    }
}

function playChargeFx(event) {
    const fx = skillFx(event.skill);
    const move = moveContext(event.actor, [], fx?.glow);
    if (REDUCED_MOTION.matches || !move.from) {
        return;
    }
    castCircle(event.actor, move.glow);
    (fx?.charge || WIND_UP).forEach((step) => step(move));
}

const HIT_STOP = 90;

function playImpact(target, critical, skill) {
    const at = fxPoint(target);
    if (!at || REDUCED_MOTION.matches) {
        return;
    }
    const hit = skillFx(skill)?.hit;
    if (hit) {
        spawnFx(hit.image, hit.emoji, at, at.size * (critical ? 1 : 0.8), FX_MOTIONS.slash, {duration: critical ? 480 : 380});
    }
    const frozen = critical ? $("#stage").getAnimations({subtree: true}).filter((animation) => animation.playState === "running") : [];
    frozen.forEach((animation) => animation.pause());
    if (critical || !hit) {
        spawnFx(critical ? "effects/crit" : "effects/impact", "💥", at, at.size * (critical ? 1.1 : 0.75), [
            {transform: "scale(0.3) rotate(-15deg)", opacity: 1},
            {transform: "scale(1.15) rotate(0deg)", opacity: 1, offset: 0.4},
            {transform: "scale(1.3) rotate(10deg)", opacity: 0}
        ], {duration: critical ? 420 : 300});
    }
    if (critical) {
        setTimeout(() => {
            frozen.forEach((animation) => animation.playState === "paused" && animation.play());
            replay($("#scene"), "quake");
        }, HIT_STOP);
    }
}

function poseKey(enemyCode, key, phase) {
    const poses = ENEMY_POSES[enemyCode];
    return poses && (poses[`${key}@${phase}`] || poses[key]);
}

function strikePose(position, enemy, key, duration = POSE_DURATION) {
    const card = fighter(position);
    const avatar = card?.querySelector("img.avatar");
    const pose = enemy && avatar && poseKey(enemy.code, key, card.classList.contains("enraged") ? 2 : 1);
    if (!pose) {
        return;
    }
    const picture = new Image();
    picture.onload = () => {
        const original = avatar.src;
        avatar.src = picture.src;
        avatar.classList.add("posing");
        setTimeout(() => {
            if (avatar.src === picture.src) {
                avatar.src = original;
            }
            avatar.classList.remove("posing");
        }, duration);
    };
    picture.src = `assets/img/animations/${pose}.webp`;
}

function playBeat(event, hp, result, index) {
    const {type, actor, target, amount} = event;
    switch (type) {
        case "SKILL":
            setActing(actor);
            if (actor !== PLAYER) {
                strikePose(actor, result.encounter.enemies[actor], event.skill);
            }
            playSkillFx(event, beatTargets(result.events, index));
            break;
        case "HIT":
        case "CRITICAL":
            if (REDUCED_MOTION.matches) {
                animateAvatar(target, type === "CRITICAL" ? "smash" : "shake");
            } else {
                knockBack(target, actor, type === "CRITICAL");
            }
            playImpact(target, type === "CRITICAL", event.skill);
            floatText(target, type === "CRITICAL" ? `-${amount}!` : `-${amount}`, type === "CRITICAL" ? "crit" : "damage");
            changeHp(hp, target, -amount);
            break;
        case "MISS":
            animateAvatar(target, "dodge");
            floatText(target, "miss", "miss");
            break;
        case "HEAL":
            floatText(target, `+${amount}`, "heal");
            changeHp(hp, target, amount);
            break;
        case "LUCK":
            floatText(target, "🍀", "info");
            break;
        case "RESTORE": {
            const resource = state.encounter?.resource?.type || myResource();
            floatText(target, `+${amount} ${resource === "MANA" ? "MP" : "SP"}`, resource.toLowerCase());
            break;
        }
        case "STATUS":
            floatText(target, statusIcon(event.status), "info");
            addAura(fighter(target), event.status);
            break;
        case "POISON":
        case "BLEED":
        case "BURN":
            animateAvatar(target, "shake");
            floatText(target, `-${amount}`, type.toLowerCase());
            changeHp(hp, target, -amount);
            break;
        case "REACTION": {
            const reaction = event.reaction || "";
            const icon = REACTION_ICONS[reaction] || "✨";
            const at = fxPoint(target);
            if (at && reaction && !REDUCED_MOTION.matches) {
                popFx(`effects/${reaction.toLowerCase()}`, icon, at, [
                    {transform: "scale(0.4)", opacity: 0},
                    {transform: "scale(1.15)", opacity: 1, offset: 0.35},
                    {transform: "scale(1.3)", opacity: 0}
                ], 750);
            }
            if (amount > 0) {
                animateAvatar(target, "shake");
                floatText(target, `${icon}-${amount}`, "damage");
                changeHp(hp, target, -amount);
            } else {
                floatText(target, icon, "info");
            }
            break;
        }
        case "SUMMON": {
            const newcomer = result.encounter.enemies[target];
            if (newcomer && !fighter(target)) {
                const card = enemyCard(newcomer);
                const risen = event.skill === "RAISE_DEAD";
                card.classList.add(risen ? "rising" : "joining");
                $("#enemies").append(card);
                hp.set(target, newcomer.hp);
                const at = risen && !REDUCED_MOTION.matches && fxPoint(target);
                if (at) {
                    spawnFx("effects/raise_dead", "💀", fxAnchor(at, "feet"), at.size * 1.2, FX_MOTIONS.linger, {duration: 1000});
                }
            }
            floatText(target, event.skill === "RAISE_DEAD" ? "💀" : "⭐", "info");
            break;
        }
        case "STUNNED":
            setActing(actor);
            animateAvatar(actor, "wobble");
            floatText(actor, statusIcon("STUN"), "info");
            break;
        case "EXTRA_TURN":
            animateAvatar(actor, "dodge");
            floatText(actor, "⚡", "info");
            break;
        case "CHARGE":
            setActing(actor);
            playChargeFx(event);
            floatText(actor, "⏳", "info");
            break;
        case "CHARGE_BROKEN":
            floatText(actor, "💨", "info");
            break;
        case "DOWN":
            fall(target);
            fighter(target)?.querySelector(".auras")?.remove();
            if (target === PLAYER) {
                $("#hero-avatar").classList.add("fainted");
                $("#stage-hero-avatar").classList.add("fainted");
            } else {
                fighter(target)?.classList.add("down");
            }
            break;
        case "PHASE_SHIFT": {
            const card = fighter(actor);
            const enemy = result.encounter.enemies[actor];
            if (card && enemy) {
                card.querySelector(".avatar").replaceWith(enemyAvatar(enemy));
                card.classList.add("enraged");
                replay(card, "phase-flash");
                strikePose(actor, enemy, "PHASE_SHIFT", BEAT_DELAYS.PHASE_SHIFT + 200);
            }
            break;
        }
    }
}

async function animateRound(result) {
    const hp = new Map([[PLAYER, state.character.hp], ...state.encounter.enemies.map((enemy) => [enemy.position, enemy.hp])]);
    $("#combat").classList.add("animating");
    $("#scene").classList.add("animating");
    try {
        for (const [index, event] of result.events.entries()) {
            log(event.text, index === 0 ? `${lineTone(event.text)} turn` : lineTone(event.text));
            playBeat(event, hp, result, index);
            await pause(BEAT_DELAYS[event.type] ?? BEAT_DELAYS.DEFAULT);
        }
    } finally {
        $("#combat").classList.remove("animating");
        $("#scene").classList.remove("animating");
    }
}

async function playAction(body) {
    const run = state.run;
    const result = await api("POST", `/characters/${state.character.id}/encounter/action`, body);
    await animateRound(result);
    result.log.slice(result.events.length).forEach((line, index) =>
        log(line, index === 0 && result.events.length === 0 ? `${lineTone(line)} turn` : lineTone(line)));
    if (result.status === "VICTORY") {
        await celebrate(result);
    }
    $("#hero-avatar").classList.remove("fainted");
    $("#stage-hero-avatar").classList.remove("fainted");
    state.character.hp = result.hp;
    state.character.maxHp = result.maxHp;
    renderCharacter();
    setEncounter(result.encounter);
    if (result.status !== "PLAYER_TURN") {
        await refreshGame();
        if (run && !state.run) {
            showRunSummary(run, result.status === "VICTORY" ? "CLEARED" : "FAINTED", result.log.slice(result.events.length));
        }
    }
    return result.status;
}

function showRunSummary(run, outcome, lines) {
    const titles = {
        CLEARED: `🏆 ${run.name} cleared!`,
        LEFT: `🏮 Back from ${run.name}`,
        FLED: `🏃 Fled from ${run.name}`,
        FAINTED: `💀 Fainted in ${run.name}`
    };
    $("#run-title").textContent = titles[outcome];
    $("#run-seed").textContent = `Seed ${run.seed}. Enter it at the entrance to dig the same tunnels again.`;
    $("#run-lines").replaceChildren(...lines.map((line) => el("li", {className: lineTone(line), textContent: line})));
    $("#run-done").textContent = `Back to ${state.character.location.name}`;
    const dialog = $("#run-dialog");
    dialog.classList.toggle("bad", outcome === "FAINTED" || outcome === "FLED");
    if (!dialog.open) {
        dialog.showModal();
    }
}

function combatItems() {
    const items = state.inventory ? state.inventory.items : [];
    return items.filter((item) => item.effect === "HEAL" || item.effect === "GUARANTEED_CRIT"
        || (RESTORED_RESOURCE[item.effect] && RESTORED_RESOURCE[item.effect] === myResource()));
}

function myResource() {
    return state.character ? classOf(state.character.characterClass)?.resource : undefined;
}

function renderCombatItems() {
    if (!state.encounter) {
        return;
    }
    $("#lucky").hidden = !state.encounter.lucky;
    $("#player-statuses").replaceChildren(...statusBadges(state.encounter.playerStatuses));
    renderAuras($("#stage-hero"), state.encounter.playerStatuses);
    updateSkillLocks();
    const items = combatItems();
    $("#combat-items").hidden = items.length === 0;
    $("#combat-items").replaceChildren(...items.map((item, index) => {
        const fullHp = item.effect === "HEAL" && state.character.hp >= state.character.maxHp;
        const alreadyLucky = item.effect === "GUARANTEED_CRIT" && state.encounter.lucky;
        const resource = state.encounter.resource;
        const fullResource = Boolean(RESTORED_RESOURCE[item.effect]) && resource && resource.current >= resource.max;
        return el("button", {
                type: "button",
                className: "combat-item",
                disabled: fullHp || alreadyLucky || fullResource,
                title: fullHp ? "Already at full HP" : alreadyLucky ? "Already feeling lucky"
                    : fullResource ? `Already full of ${resource.type.toLowerCase()}` : "Uses your turn",
                onclick: () => actWithItem(item)
            },
            index < 10 - FIRST_ITEM_KEY ? el("kbd", {textContent: String(index + FIRST_ITEM_KEY)}) : null,
            itemIcon(item, "small"),
            ` ${item.name} `,
            el("span", {className: "quantity", textContent: `×${item.quantity}`}),
            el("small", {textContent: effectText(item)}));
    }));
}

const BONUS_LABELS = [
    ["maxHp", "HP"], ["physicalAttack", "ATK"], ["magicAttack", "MATK"],
    ["physicalDefense", "DEF"], ["magicDefense", "MDEF"],
    ["strength", "STR"], ["agility", "AGI"], ["intelligence", "INT"], ["vitality", "VIT"], ["luck", "LUCK"]
];

function mainAttributeLabel() {
    return attributeLabel(state.character.stats.mainAttribute);
}

function bonusText(bonus) {
    return BONUS_LABELS
        .filter(([stat]) => bonus[stat])
        .map(([stat, label]) => `${bonus[stat] > 0 ? "+" : ""}${bonus[stat]} ${label}`)
        .join(" ");
}

function renderInventory(inventory) {
    state.inventory = inventory;
    Object.assign(state.character, {
        hp: inventory.hp, maxHp: inventory.maxHp, stats: inventory.stats,
        gold: inventory.gold
    });
    renderCharacter();
    renderInventoryPanel();
    renderCombatItems();
    updateSkillLocks();
    if (state.shop && !$("#shop").hidden) {
        renderShop(state.shop);
    }
    if (state.workbench && !$("#workbench").hidden) {
        renderWorkbench(state.workbench);
    }
}

function itemKind(item) {
    return item.slot ? "gear" : item.effect ? "usable" : item.keyItem ? "key" : "materials";
}

function itemKey(item) {
    return `${item.code}:${item.equipped}`;
}

function selectedItem(items) {
    const key = state.selectedItem;
    if (!key) {
        return null;
    }
    const code = key.split(":")[0];
    return items.find((item) => itemKey(item) === key) || items.find((item) => item.code === code) || null;
}

function selectItem(item) {
    state.selectedItem = item && state.selectedItem !== itemKey(item) ? itemKey(item) : null;
    renderInventoryPanel();
}

function renderInventoryPanel() {
    const items = state.inventory.items;
    const selected = selectedItem(items);
    state.selectedItem = selected ? itemKey(selected) : null;
    const isSelected = (item) => selected && itemKey(item) === itemKey(selected);
    const tile = (item, extraClass = "") => el("button", {
            type: "button",
            className: `inv-tile${extraClass}${isSelected(item) ? " selected" : ""}${usableByMe(item) ? "" : " foreign"}`,
            title: `${item.name} · ${itemMeta(item)}`,
            ariaLabel: item.name,
            onclick: () => selectItem(item)
        },
        itemIcon(item, "tile"),
        item.quantity > 1 ? el("span", {className: "tile-count", textContent: item.quantity}) : null);

    const twoHanded = items.find((item) => item.equipped && item.slot === "WEAPON" && item.twoHanded);
    const slots = SLOT_ORDER.map((slot) => {
        const worn = items.find((item) => item.equipped && item.slot === slot);
        const blocked = slot === "OFF_HAND" && twoHanded;
        return el("div", {className: "slot"},
            worn
                ? tile(worn, " worn")
                : el("span", {
                    className: `inv-tile empty${blocked ? " blocked" : ""}`,
                    textContent: ITEM_FALLBACK_ICONS[slot],
                    title: blocked ? `${twoHanded.name} needs both paws` : `No ${slotLabel(slot).toLowerCase()} equipped`
                }),
            el("span", {className: "slot-label", textContent: slotLabel(slot)}));
    });

    const order = (item) => (item.slot ? SLOT_ORDER.indexOf(item.slot) : SLOT_ORDER.length + (item.effect ? 0 : 1));
    const bag = items.filter((item) => !item.equipped).sort((a, b) => (order(a) - order(b))
        || (RARITY_ORDER.indexOf(b.rarity) - RARITY_ORDER.indexOf(a.rarity)) || a.name.localeCompare(b.name));
    if (!bag.some((item) => itemKind(item) === state.inventoryFilter)) {
        state.inventoryFilter = "all";
    }
    const kinds = ["all", "gear", "usable", "materials"];
    if (bag.some((item) => item.keyItem)) {
        kinds.push("key");
    }
    const filters = kinds.map((filter) => {
        const count = bag.filter((item) => filter === "all" || itemKind(item) === filter).length;
        return el("button", {
                type: "button",
                className: `chip${state.inventoryFilter === filter ? " active" : ""}`,
                disabled: count === 0 && filter !== "all",
                onclick: () => {
                    state.inventoryFilter = filter;
                    renderInventoryPanel();
                }
            },
            `${filter[0].toUpperCase()}${filter.slice(1)} `,
            el("span", {className: "chip-count", textContent: count}));
    });
    const shown = bag.filter((item) => state.inventoryFilter === "all" || itemKind(item) === state.inventoryFilter);

    $("#inventory").replaceChildren(
        el("div", {className: "slots"}, ...slots),
        el("dl", {className: "inv-stats", ariaLabel: "Combat stats with this gear"},
            ...combatStatRows({maxHp: state.inventory.maxHp, stats: state.inventory.stats})),
        el("div", {className: "chips"}, ...filters),
        shown.length
            ? el("div", {className: "inv-grid"}, ...shown.map((item) => tile(item)))
            : el("p", {className: "muted small inv-empty", textContent: "Nothing here. Such empty."}),
        itemDetails(selected, items));
}

function statCompare(item, items) {
    if (!item.slot || item.equipped) {
        return null;
    }
    if (!usableByMe(item)) {
        return el("div", {className: "compare"},
            el("span", {className: "down", textContent: `Not for a ${classOf(state.character.characterClass)?.name || "Cheems"}. Sell it.`}));
    }
    const replaced = items.filter((other) => other.equipped && clashes(item, other));
    const sum = (list, read) => list.reduce((total, other) => total + read(other), 0);
    const diffs = [
        ...BONUS_LABELS.map(([stat, label]) =>
            [label, item.bonus[stat] - sum(replaced, (other) => other.bonus[stat])]),
        ...Object.keys(PASSIVE_TEXT).map((effect) =>
            [effect, passiveAmount(item, effect) - sum(replaced, (other) => passiveAmount(other, effect))])
    ].filter(([, diff]) => diff !== 0);
    const versus = replaced.length ? `vs ${replaced.map((other) => other.name).join(" + ")}:` : "Empty slot:";
    return el("div", {className: "compare"},
        el("span", {className: "muted", textContent: versus}),
        ...diffs.map(([label, diff]) => el("span", {
            className: diff > 0 ? "up" : "down",
            textContent: PASSIVE_TEXT[label]
                ? `${diff > 0 ? "▲ " : "▼ "}${PASSIVE_TEXT[label](Math.abs(diff)).replace(/^\+/, diff > 0 ? "+" : "−")}`
                : `${diff > 0 ? "▲ +" : "▼ −"}${Math.abs(diff)} ${label}`
        })),
        diffs.length ? null : el("span", {className: "muted", textContent: "same stats"}),
        replaced.some((other) => other.slot !== item.slot)
            ? el("span", {className: "down", textContent: item.twoHanded ? "Takes off your off-hand too." : "Takes off your two-handed weapon."})
            : null);
}

function clashes(item, other) {
    const bothPaws = (weapon, offHand) => weapon.twoHanded && offHand.slot === "OFF_HAND";
    return other.slot === item.slot || bothPaws(item, other) || bothPaws(other, item);
}

function passiveAmount(item, effect) {
    const passive = (item.passives || []).find((candidate) => candidate.effect === effect);
    return passive ? passive.amount : 0;
}

function passiveText(item) {
    return (item.passives || []).map((passive) => PASSIVE_TEXT[passive.effect]?.(passive.amount)).filter(Boolean).join(", ");
}

function slotLabel(slot) {
    return SLOT_LABELS[slot] || slot;
}

function gripText(item) {
    if (item.slot === "WEAPON" && "twoHanded" in item) {
        return item.twoHanded ? "two-handed" : "one-handed";
    }
    return item.offHandKind ? OFF_HAND_KINDS[item.offHandKind] || item.offHandKind : null;
}

function itemDetails(item, items) {
    if (!item) {
        return el("div", {className: "inv-details hint muted small", textContent: "Pick an item to see what it does."});
    }
    const fighting = Boolean(state.encounter);
    const button = (className, textContent, onclick) =>
        el("button", {type: "button", className, textContent, disabled: fighting, onclick});
    return el("div", {className: `inv-details item${item.equipped ? " equipped" : ""}`},
        el("div", {className: "row"},
            el("span", {className: "item-title"},
                itemIcon(item),
                el("span", {className: `name rarity-${item.rarity}`, textContent: item.name},
                    item.quantity > 1 ? el("span", {className: "quantity", textContent: ` ×${item.quantity}`}) : null)),
            el("span", {className: `badge rarity-${item.rarity}`, textContent: item.equipped ? `${item.rarity} · WORN` : item.rarity})),
        el("p", {textContent: item.description}),
        el("div", {className: "meta", textContent: item.keyItem
            ? `${itemMeta(item)} · can't be sold`
            : `${itemMeta(item)} · sells for ${item.sellValue} gold`}),
        statCompare(item, items),
        el("div", {className: "actions item-actions"},
            RESTORED_RESOURCE[item.effect]
                ? el("button", {type: "button", className: "secondary locked", textContent: "Fight only", disabled: true,
                    title: usableByMe(item) ? "Drink it in a fight, between fights it refills on its own"
                        : classTag(item).slice(3)})
                : item.effect
                ? button("primary", "Use", () => useItem(item))
                : item.slot
                    ? el("button", {
                    type: "button",
                    className: `${item.equipped ? "secondary" : "primary"}${usableByMe(item) ? "" : " locked"}`,
                    textContent: item.equipped ? "Unequip" : "Equip",
                    disabled: fighting || (!item.equipped && !usableByMe(item)),
                    title: usableByMe(item) ? "" : classTag(item).slice(3),
                    onclick: () => toggleItem(item)
                })
                    : null,
            item.equipped || item.keyItem ? null : button("secondary", "Sell", () => sellItem(item, 1)),
            item.quantity > 1 && !item.keyItem ? button("secondary", "Sell all", () => sellItem(item, item.quantity)) : null));
}

async function sellItem(item, quantity) {
    const precious = item.rarity === "EPIC" || item.rarity === "LEGENDARY";
    if (precious && !confirm(`Sell ${quantity > 1 ? `${quantity}× ` : ""}${item.name}? Very rare. Much regret?`)) {
        return;
    }
    await guarded(async () => {
        const inventory = await api("POST", `/characters/${state.character.id}/inventory/sell`, {code: item.code, quantity});
        renderInventory(inventory);
        const label = quantity > 1 ? `${quantity}× ${item.name}` : item.name;
        log(`${state.character.name} sells ${label} for ${item.sellValue * quantity} gold. Stonks.`, "loot");
    });
}

async function toggleItem(item) {
    await guarded(async () => {
        const action = item.equipped ? "unequip" : "equip";
        const inventory = await api("POST", `/characters/${state.character.id}/inventory/${item.id}/${action}`);
        renderInventory(inventory);
        log(`${state.character.name} ${item.equipped ? "takes off" : "puts on"} ${item.name}.`, "loot");
    });
}

const QUEST_FILTERS = {
    active: {label: "Active", statuses: ["READY", "ACTIVE"], empty: "No quests in progress. Look for a ! over an NPC."},
    available: {label: "Available", statuses: ["AVAILABLE", "LOCKED"], empty: "Nobody you met has work. Much explore."},
    completed: {label: "Completed", statuses: ["COMPLETED"], empty: "Nothing finished yet. Such fresh."},
    all: {label: "All", statuses: ["READY", "ACTIVE", "AVAILABLE", "LOCKED", "COMPLETED"], empty: "No quests known yet."}
};

function renderQuests(quests) {
    state.quests = quests;
    const ready = quests.filter((quest) => quest.status === "READY").length;
    $("#quest-badge").textContent = ready;
    $("#quest-badge").hidden = !ready;
    $("#quest-badge").title = `${ready} quest${ready === 1 ? "" : "s"} to report back`;
    const inFilter = (key) => quests.filter((quest) => QUEST_FILTERS[key].statuses.includes(quest.status));
    const chosen = QUEST_FILTERS[state.questFilter] ? state.questFilter : "active";
    const filter = !state.questFilterPicked && chosen === "active" && !inFilter("active").length
        && inFilter("available").length ? "available" : chosen;
    $("#quest-filters").replaceChildren(...Object.entries(QUEST_FILTERS).map(([key, {label}]) => el("button", {
            type: "button",
            className: `chip${filter === key ? " active" : ""}`,
            ariaPressed: String(filter === key),
            onclick: () => {
                state.questFilter = key;
                state.questFilterPicked = true;
                renderQuests(state.quests);
            }
        },
        `${label} `,
        el("span", {className: "chip-count", textContent: inFilter(key).length}))));
    const order = QUEST_FILTERS.all.statuses;
    const shown = inFilter(filter).sort((a, b) => order.indexOf(a.status) - order.indexOf(b.status));
    if (!shown.length) {
        $("#quest-list").replaceChildren(el("li", {className: "muted small", textContent: QUEST_FILTERS[filter].empty}));
        return;
    }
    $("#quest-list").replaceChildren(...shown.map((quest) => {
        const progress = el("div", {className: "bar"}, el("div", {className: "fill exp"}));
        progress.firstChild.style.width = `${(quest.progress / quest.requiredAmount) * 100}%`;
        const reward = [`${quest.rewardExp} EXP`, quest.rewardGold ? `${quest.rewardGold} gold` : null, quest.rewardItem]
            .filter(Boolean).join(" + ");
        const started = ["ACTIVE", "READY", "COMPLETED"].includes(quest.status);
        const objective = `${OBJECTIVE_VERBS[quest.objectiveType]} ${quest.target}: ${quest.progress}/${quest.requiredAmount}`;
        const requires = [quest.requires, quest.requiredLevel ? `level ${quest.requiredLevel}` : null]
            .filter(Boolean).join(", ");
        const task = {
            LOCKED: `Requires: ${requires}`,
            AVAILABLE: `Talk to ${quest.giver} in ${quest.giverLocation}`,
            READY: `Report back to ${quest.giver} in ${quest.giverLocation}`
        }[quest.status] || objective;
        const meta = `${task} · Reward: ${reward}`;
        return el("li", {className: `item${quest.status === "LOCKED" ? " locked" : ""}`},
            el("div", {className: "row"},
                el("span", {className: "name", textContent: quest.name}),
                el("span", {className: `badge ${quest.status}`, textContent: quest.status})),
            el("p", {textContent: quest.description}),
            started ? progress : null,
            el("div", {className: "row meta"},
                el("span", {textContent: meta})));
    }));
}

function showPanel(panel) {
    for (const tab of document.querySelectorAll("#game .tab")) {
        tab.classList.toggle("active", tab.dataset.panel === panel);
        tab.setAttribute("aria-selected", String(tab.dataset.panel === panel));
    }
    $("#drawer-title").textContent = drawerTitle(panel);
    $("#inventory").hidden = panel !== "inventory";
    $("#quests").hidden = panel !== "quests";
    $("#shop").hidden = panel !== "shop";
    $("#workbench").hidden = panel !== "workbench";
    $("#healer").hidden = panel !== "healer";
    if (panel === "shop") {
        guarded(async () => renderShop(await api("GET", `/characters/${state.character.id}/shop`)));
    }
    if (panel === "workbench") {
        guarded(async () => renderWorkbench(await api("GET", `/characters/${state.character.id}/workbench`)));
    }
    if (panel === "healer") {
        renderHealer();
    }
    syncQuickActions();
}

function effectText(item) {
    switch (item.effect) {
        case "HEAL": return `heals ${item.effectPower} HP`;
        case "PERMANENT_MAIN_ATTRIBUTE": return `+${item.effectPower} ${mainAttributeLabel()} forever`;
        case "GUARANTEED_CRIT": return "next attack crits";
        case "RESTORE_MANA": return `restores ${item.effectPower} mana in a fight`;
        case "RESTORE_STAMINA": return `restores ${item.effectPower} stamina in a fight`;
        default: return "";
    }
}

function usableByMe(item) {
    const resource = RESTORED_RESOURCE[item.effect];
    if (resource) {
        return resource === myResource();
    }
    return !item.requiredClass || item.requiredClass === state.character.characterClass;
}

function classTag(item) {
    const resource = RESTORED_RESOURCE[item.effect];
    if (resource) {
        return ` · for ${resource === "MANA" ? "mana" : "stamina"} users only`;
    }
    return item.requiredClass ? ` · ${classOf(item.requiredClass)?.name || item.requiredClass} only` : "";
}

function itemMeta(item) {
    if (item.effect) {
        return `CONSUMABLE · ${item.rarity} · ${effectText(item)}${usableByMe(item) ? "" : classTag(item)}`;
    }
    return item.slot
        ? [[slotLabel(item.slot), gripText(item)].filter(Boolean).join(" "), item.rarity,
            [bonusText(item.bonus), passiveText(item)].filter(Boolean).join(", ")].filter(Boolean).join(" · ")
            + classTag(item)
        : item.keyItem
            ? `KEY ITEM · ${item.rarity} · opens the way`
            : `MATERIAL · ${item.rarity} · for the workbench`;
}

function renderShop(shop) {
    state.shop = shop;
    const gold = state.character.gold;
    $("#shop").replaceChildren(
        el("li", {className: "item npc"},
            npcCard(shop.keeper.code, shop.keeper.name, shop.keeper.greeting,
                el("span", {className: "price", textContent: `You have ${gold} gold`}))),
        ...shop.offers.map((offer) => el("li", {className: "item"},
            el("div", {className: "row"},
                el("span", {className: "item-title"},
                    itemIcon(offer),
                    el("span", {className: `name rarity-${offer.rarity}`, textContent: offer.name})),
                el("span", {className: "actions"},
                    el("span", {className: "price", textContent: `${offer.price} gold`}),
                    el("button", {
                        type: "button",
                        className: "primary",
                        textContent: "Buy",
                        disabled: gold < offer.price,
                        title: gold < offer.price ? "Much poor" : "",
                        onclick: () => buyItem(offer)
                    }))),
            el("p", {textContent: offer.description}),
            el("div", {className: "meta", textContent: itemMeta(offer)}))));
}

function npcCard(npc, name, line, meta) {
    return el("div", {className: "npc-row"},
        el("img", {
            className: "npc-portrait",
            src: `assets/img/npc/${npc}_portrait.webp`,
            alt: "",
            width: 96,
            height: 96
        }),
        el("div", {className: "npc-text"},
            el("span", {className: "name", textContent: name}),
            el("p", {textContent: line}),
            el("div", {className: "meta"}, meta)));
}

function renderHealer() {
    const c = state.character;
    const price = c.location.healPricePerHp;
    if (!price) {
        return;
    }
    const missing = c.maxHp - c.hp;
    const affordable = Math.min(missing, Math.floor(c.gold / price));
    const fighting = Boolean(state.encounter);
    let label = `Heal ${affordable} HP (${affordable * price} gold)`;
    let title = "";
    if (missing === 0) {
        label = "Already full HP";
        title = "Such healthy";
    } else if (affordable === 0) {
        label = "Much poor";
        title = `Needs at least ${price} gold`;
    } else if (affordable < missing) {
        title = `Full heal needs ${missing * price} gold`;
    }
    $("#healer").replaceChildren(el("li", {className: "item npc"},
        npcCard("monk", "Monk Doge",
            "Calm herbal tea for tired Doges. No bonking in here. Much peace.",
            el("span", {className: "price", textContent: `${price} gold per HP`})),
        el("div", {
            className: "meta",
            textContent: missing === 0
                ? `HP ${c.hp} / ${c.maxHp}. Nothing to heal.`
                : `HP ${c.hp} / ${c.maxHp} · full heal ${missing * price} gold · you have ${c.gold} gold`
        }),
        el("div", {className: "actions item-actions"},
            el("button", {
                type: "button",
                className: "primary",
                textContent: label,
                title,
                disabled: fighting || affordable === 0,
                onclick: heal
            }))));
}

async function heal() {
    await guarded(async () => {
        const result = await api("POST", `/characters/${state.character.id}/heal`);
        Object.assign(state.character, {hp: result.hp, maxHp: result.maxHp, gold: result.gold});
        if (state.inventory) {
            Object.assign(state.inventory, {hp: result.hp, maxHp: result.maxHp, gold: result.gold});
            renderInventory(state.inventory);
        } else {
            renderCharacter();
        }
        log(result.message, "good");
    });
}

async function buyItem(offer) {
    await guarded(async () => {
        const inventory = await api("POST", `/characters/${state.character.id}/shop/buy`, {code: offer.code, quantity: 1});
        renderInventory(inventory);
        log(`${state.character.name} buys ${offer.name} for ${offer.price} gold.`, "loot");
    });
}

function ownedCopies(code) {
    const items = state.inventory ? state.inventory.items : [];
    return items.filter((item) => item.code === code && !item.equipped).reduce((sum, item) => sum + item.quantity, 0);
}

function renderWorkbench(workbench) {
    state.workbench = workbench;
    const fighting = Boolean(state.encounter);
    $("#workbench").replaceChildren(
        el("li", {className: "shop-header muted small", textContent: `${workbench.location} workbench. Much craft. Worn items stay on.`}),
        ...workbench.recipes.map((recipe) => {
            const ingredients = recipe.ingredients.map((ingredient) => ({...ingredient, owned: ownedCopies(ingredient.code)}));
            const craftable = Math.min(...ingredients.map((ingredient) => Math.floor(ingredient.owned / ingredient.required)));
            return el("li", {className: `item recipe${craftable > 0 ? " ready" : ""}`},
                el("div", {className: "row"},
                    el("span", {className: "item-title"},
                        itemIcon(recipe),
                        el("span", {className: `name rarity-${recipe.rarity}`, textContent: recipe.name})),
                    el("span", {className: "actions"},
                        craftable > 1 ? el("span", {className: "quantity", textContent: `×${craftable}`}) : null,
                        el("button", {
                            type: "button",
                            className: "primary",
                            textContent: "Craft",
                            disabled: fighting || craftable === 0,
                            title: craftable === 0 ? "Not enough materials" : "",
                            onclick: () => craftItem(recipe)
                        }))),
                el("p", {textContent: recipe.description}),
                el("ul", {className: "ingredients"}, ...ingredients.map((ingredient) =>
                    el("li", {className: `ingredient${ingredient.owned >= ingredient.required ? " enough" : ""}`},
                        itemIcon(ingredient, "small"),
                        el("span", {className: `rarity-${ingredient.rarity}`, textContent: ingredient.name}),
                        el("span", {
                            className: "count",
                            textContent: `${Math.min(ingredient.owned, ingredient.required)}/${ingredient.required}`
                        })))),
                el("div", {className: "meta", textContent: itemMeta(recipe)}));
        }));
}

async function craftItem(recipe) {
    await guarded(async () => {
        const result = await api("POST", `/characters/${state.character.id}/workbench/craft`, {code: recipe.code, quantity: 1});
        result.log.forEach((line) => log(line));
        state.workbench = result.workbench;
        await refreshGame();
    });
}

async function useItem(item) {
    await guarded(async () => {
        const main = state.character.stats.mainAttribute.toLowerCase();
        const before = {hp: state.character.hp, main: state.character.stats.attributes[main]};
        const inventory = await api("POST", `/characters/${state.character.id}/inventory/${item.id}/use`);
        renderInventory(inventory);
        const name = state.character.name;
        if (item.effect === "HEAL") {
            log(`${name} eats ${item.name} and heals ${inventory.hp - before.hp} HP. Much yum.`, "good");
        } else if (item.effect === "PERMANENT_MAIN_ATTRIBUTE") {
            const after = inventory.stats.attributes[main];
            log(`${name} invests in ${item.name}. ${mainAttributeLabel()} ${before.main} → ${after}. To the moon!`, "level");
        } else {
            log(`${name} uses ${item.name}.`, "loot");
        }
    });
}

function closeDialogs(...selectors) {
    for (const selector of selectors) {
        if ($(selector).open) {
            $(selector).close();
        }
    }
}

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
