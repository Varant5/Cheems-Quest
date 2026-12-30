export const TOKEN_KEY = "cheemsquest.token";
export const CHARACTER_KEY = "cheemsquest.character";
export const SLOT_ORDER = ["WEAPON", "OFF_HAND", "HEAD", "NECK", "BODY", "GLOVES", "BOOTS", "RING"];
export const RARITY_ORDER = ["COMMON", "RARE", "EPIC", "LEGENDARY"];
export const KEY_DIRECTIONS = {
    ArrowUp: "NORTH", w: "NORTH",
    ArrowDown: "SOUTH", s: "SOUTH",
    ArrowLeft: "WEST", a: "WEST",
    ArrowRight: "EAST", d: "EAST",
    r: "UP", f: "DOWN"
};
export const TALENT_ICONS = {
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
export const PASSIVE_TEXT = {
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
export const ELEMENTS = [
    {key: "fire", name: "Fire", icon: "🔥"},
    {key: "water", name: "Water", icon: "💧"},
    {key: "earth", name: "Earth", icon: "🪨"},
    {key: "lightning", name: "Lightning", icon: "⚡"}
];
export const GEAR_REQUIREMENTS = {
    TWO_HANDED_WEAPON: {text: "a two-handed weapon", met: (loadout) => loadout.twoHanded},
    SHIELD: {text: "a shield", met: (loadout) => loadout.offHand === "SHIELD"},
    OFF_HAND_BLADE: {text: "an off-hand blade", met: (loadout) => ["DAGGER", "HIDDEN_BLADE"].includes(loadout.offHand)}
};
export const ELEMENT_DAMAGE = {
    FIRE_DAMAGE_PERCENT: "FIRE",
    WATER_DAMAGE_PERCENT: "WATER",
    EARTH_DAMAGE_PERCENT: "EARTH",
    LIGHTNING_DAMAGE_PERCENT: "LIGHTNING"
};
export const SLOT_LABELS = {OFF_HAND: "OFF-HAND"};
export const OFF_HAND_KINDS = {SHIELD: "Shield", TOME: "Tome", ORB: "Orb", DAGGER: "Dagger", HIDDEN_BLADE: "Hidden blade"};
export const ATTRIBUTES = [
    {key: "strength", label: "STR", name: "Strength", icon: "💪"},
    {key: "agility", label: "AGI", name: "Agility", icon: "🐾"},
    {key: "intelligence", label: "INT", name: "Intelligence", icon: "🧠"},
    {key: "vitality", label: "VIT", name: "Vitality", icon: "❤️"},
    {key: "luck", label: "LUCK", name: "Luck", icon: "🍀"}
];
export const FIRST_ITEM_KEY = 6;
export const FLOW_LAYOUT = "(orientation: portrait) and (max-width: 1024px), (max-width: 600px)";
export const STATUS_ICONS = {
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
export const LASTING_STATUSES = ["BLIND", "VULNERABLE", "PUMPED", "BONUS_ACTION", "HASTE"];
export const SKILL_BLOCKERS = {MANA_NAP: "DROWSY"};
export const OBJECTIVE_VERBS = {DEFEAT_ENEMY: "Defeat", VISIT_LOCATION: "Visit", COLLECT_ITEM: "Find", CLEAR_DUNGEON: "Clear"};
export const EXIT_SPOTS = {
    NORTH: {x: 50, y: 26, arrow: "↑", key: "W"},
    SOUTH: {x: 50, y: 88, arrow: "↓", key: "S"},
    WEST: {x: 9, y: 56, arrow: "←", key: "A"},
    EAST: {x: 91, y: 56, arrow: "→", key: "D"},
    UP: {x: 25, y: 45, arrow: "⇧", key: "R"},
    DOWN: {x: 75, y: 45, arrow: "⇩", key: "F"}
};
export const VERTICAL = new Set(["UP", "DOWN"]);
export const TYPE_DELAY = 18;
export const ENEMY_POSES = {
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
export const ENEMY_IDLE = {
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
export const POSE_DURATION = 900;
export const ENEMY_SCALE = {
    BUFF_DOGE: 1.45,
    SNOW_DOGE: 1.4,
    LICH_DOGE: 1.4,
    GOLD_DIGGER_DOGE: 1.35,
    HEAD_LIBRARIAN: 1.35,
    ARCANE_GARGOYLE: 1.2,
    UPPERPART_DOGE: 1.2,
    BANKER_DOGE: 1.4
};
export const AURA_PARTS = {
    STUN: 3, POISON: 3, BLEED: 2, DROWSY: 2, PUMPED: 1, VULNERABLE: 1, BLIND: 0, SHADES: 1, ROBBED: 0,
    BURN: 3, WET: 2, SLOW: 1, SHOCKED: 2, ARMOR_SHRED: 1, MELTED: 2, HIDDEN: 0, PROTECTED: 1, REFLECT: 1, RAGE: 2,
    HASTE: 2, BONUS_ACTION: 0
};
export const BREATH = {normal: 2.6, boss: 3.4, winded: 1.1};
export const WINDED_BELOW = 0.25;
export const STAGE_SPOTS = {
    DEFAULT: {hero: {x: 14, y: 94}, foes: {x: 66, y: 88}},
    BUFF_DOGE_FITNESS: {hero: {x: 40, y: 86}, foes: {x: 74, y: 86}},
    BUFF_DOGE_WEIGHT_ROOM: {hero: {x: 30, y: 88}, foes: {x: 66, y: 86}},
    BUFF_DOGE_BASEMENT: {hero: {x: 28, y: 92}, foes: {x: 60, y: 88}}
};
export const MAP_CELL = {width: 112, height: 64, gapX: 26, gapY: 22, padding: 16};
export const SVG_NS = "http://www.w3.org/2000/svg";
export const PLAYER = -1;
export const BEAT_DELAYS = {DEFAULT: 420, SKILL: 300, DOWN: 650, PHASE_SHIFT: 1000, SUMMON: 900};
export const FX_TARGET_BEATS = new Set(["HIT", "CRITICAL", "MISS", "STATUS"]);
export const REDUCED_MOTION = window.matchMedia("(prefers-reduced-motion: reduce)");
export const SCENE_DEBUG = new URLSearchParams(window.location.search).get("debug") === "scene";
export const ITEM_FALLBACK_ICONS = {
    WEAPON: "🗡️", OFF_HAND: "🛡️", HEAD: "🎩", NECK: "📿", BODY: "🧥", GLOVES: "🧤", BOOTS: "🥾", RING: "💍",
    HEAL: "🍔", GUARANTEED_CRIT: "🎲", PERMANENT_MAIN_ATTRIBUTE: "🪙", MATERIAL: "💎",
    RESTORE_MANA: "🧪", RESTORE_STAMINA: "🦴"
};
export const RESTORED_RESOURCE = {RESTORE_MANA: "MANA", RESTORE_STAMINA: "STAMINA"};
export const HERO_AVATARS = {
    WARRIOR: "assets/img/hero/cheems.webp",
    MAGE: "assets/img/hero/mage.webp",
    ROGUE: "assets/img/hero/rogue.webp"
};
export const LEGENDARY_AVATARS = {
    WARRIOR: "assets/img/hero/hero_baseball.webp",
    MAGE: "assets/img/hero/mage_legendary.webp",
    ROGUE: "assets/img/hero/rogue_legendary.webp"
};
export const ROOMS = {
    FIGHT: {icon: "⚔️", name: "Fight"},
    ELITE: {icon: "💀", name: "Elite pack"},
    TREASURE: {icon: "💰", name: "Treasure"},
    REST: {icon: "🔥", name: "Rest"},
    BOSS: {icon: "👑", name: "Boss"},
    LOCKED_CHEST: {icon: "🔒", name: "Locked chest"},
    TRAP: {icon: "🪤", name: "Trap"},
    GUARD_POST: {icon: "💂", name: "Guard post"}
};
export const ROOM_STATES = {CURRENT: "you are here", CLEARED: "cleared", AVAILABLE: "click to enter", LOCKED: "out of reach"};
export const DUNGEON_CELL = {width: 300, row: 62, radius: 21, icon: 32, padding: 26};
