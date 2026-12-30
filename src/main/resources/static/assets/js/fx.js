import {animateAvatar, fighter, fxPoint, replay} from "./combat.js";
import {ENEMY_POSES, PLAYER, REDUCED_MOTION} from "./config.js";
import {$, el, state} from "./core.js";

export function spawnFx(image, fallback, at, size, keyframes, options) {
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

export const REACTION_ICONS = {
    SHOCK: "⚡", STEAM: "♨️", MUD: "🟫", MAGMA: "🌋", BLUE_FLAME: "🔵", ISOLATION: "🧱", OVERLOAD: "💥"
};
export function castCircle(position, glow) {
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

export function afterimages(actor, target, ratio) {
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

export function dash(actor, target, ratio) {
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

export function equippedWeapon() {
    const items = state.inventory ? state.inventory.items : [];
    return items.find((item) => item.equipped && item.slot === "WEAPON");
}

export function swingWeapon(actor, at) {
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

export function flyFx(image, fallback, from, to, {arc = 0, spin = 0, grow = 1, duration = 320} = {}) {
    const dx = to.x - from.x;
    const dy = to.y - from.y;
    spawnFx(image, fallback, from, from.size * 0.55, [
        {transform: "translate(0, 0) rotate(0) scale(0.6)", opacity: 0},
        {transform: `translate(${dx / 2}px, ${dy / 2 - arc}px) rotate(${spin / 2}deg) scale(${(0.6 + grow) / 2})`, opacity: 1, offset: 0.5},
        {transform: `translate(${dx}px, ${dy}px) rotate(${spin}deg) scale(${grow})`, opacity: 1, offset: 0.9},
        {transform: `translate(${dx}px, ${dy}px) rotate(${spin}deg) scale(${grow})`, opacity: 0}
    ], {duration, easing: "linear"});
}

export function popFx(image, fallback, at, keyframes, duration) {
    spawnFx(image, fallback, at, at.size * 0.7, keyframes, {duration});
}

export const FX_MOTIONS = {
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

export function withArt(move, ...art) {
    move.art = art;
    return move;
}

export function fxAnchor(point, anchor) {
    const shift = {center: 0, above: -0.5, high: -0.55, feet: 0.3, low: 0.25}[anchor] ?? 0;
    return {x: point.x, y: point.y + point.size * shift, size: point.size};
}

export function pop(image, emoji, {on = "target", anchor = "center", motion = "burst", duration = 600, scale = 0.7, delay = 0} = {}) {
    return withArt((move) => {
        const points = {self: [move.from], target: move.to ? [move.to] : [], targets: move.points}[on];
        points.forEach((point, index) => {
            const at = fxAnchor(point, anchor);
            spawnFx(image, emoji, at, at.size * scale, FX_MOTIONS[motion], {duration, delay: delay + index * 70, fill: "both"});
        });
    }, image);
}

export function bolt(image, emoji, options = {}) {
    return withArt((move) => {
        if (move.to) {
            flyFx(image, emoji, move.from, move.to, options);
        }
    }, image);
}

export function grab(image, emoji, options = {}) {
    return withArt((move) => {
        if (move.to) {
            setTimeout(() => flyFx(image, emoji, move.to, move.from, options), options.after ?? 0);
        }
    }, image);
}

export function stream(image, emoji, count, options = {}) {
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

export function lob(image, emoji, options = {}) {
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

export function chain(image, emoji) {
    return withArt((move) => {
        const path = [move.from, ...move.points];
        path.slice(1).forEach((point, hop) => setTimeout(() => {
            flyFx(image, emoji, path[hop], point, {grow: 1.2, duration: 200});
        }, hop * 170));
    }, image);
}

export function cast() {
    return (move) => {
        castCircle(move.actor, move.glow);
        animateAvatar(move.actor, "lunge");
    };
}

export function lunge(ratio) {
    return (move) => move.to ? dash(move.actor, move.targets[0], ratio) : animateAvatar(move.actor, "lunge");
}

export function shadows(ratio, times = 1) {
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

export function swing() {
    return (move) => move.to && swingWeapon(move.actor, move.to);
}

export function pose(className) {
    return (move) => animateAvatar(move.actor, className);
}

export function shake(className) {
    return () => replay($("#scene"), className);
}

export function tint(color) {
    return () => {
        const veil = el("div", {className: "fx-tint"});
        veil.style.setProperty("--tint", color);
        $("#stage-fx").append(veil);
        veil.animate([{opacity: 0}, {opacity: 1, offset: 0.25}, {opacity: 0}], {duration: 650, easing: "ease-out"})
            .finished.then(() => veil.remove(), () => veil.remove());
    };
}

export function blink() {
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

export function spinPath() {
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

export function later(ms, ...moves) {
    return withArt((move) => setTimeout(() => moves.forEach((step) => step(move)), ms),
        ...moves.flatMap((step) => step.art || []));
}

export const ELEMENT_HITS = {
    fire: {image: "effects/fire_hit", emoji: "🔥", glow: "#ff9a4a"},
    water: {image: "effects/water_hit", emoji: "💦", glow: "#7fc8ff"},
    earth: {image: "effects/earth_hit", emoji: "🪨", glow: "#c8a36a"},
    lightning: {image: "effects/lightning_hit", emoji: "⚡", glow: "#ffe36a"}
};
export const SLASH_HIT = {image: "effects/slash", emoji: "🗡️"};
export const CLAW_HIT = {image: "effects/claw_marks", emoji: "🐾"};
export const STAB_HIT = {image: "effects/stab", emoji: "🔪"};
export const WIND_UP = [pop("effects/wind_up", "⏳", {on: "self", motion: "swirl", duration: 800, scale: 1})];

export const SKILL_FX = {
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

export function skillFx(skill) {
    const fx = SKILL_FX[skill];
    if (!fx) {
        return null;
    }
    const element = ELEMENT_HITS[fx.element];
    return {...fx, glow: fx.glow || element?.glow || "#c9a6ff", hit: fx.hit || element};
}

export function skillArt(skill) {
    const fx = skillFx(skill);
    return fx ? [...fx.moves, ...(fx.charge || [])].flatMap((step) => step.art || []).concat(fx.hit ? [fx.hit.image] : []) : [];
}

export const PRELOADED = new Set();

export function preload(paths) {
    paths.filter((path) => !PRELOADED.has(path)).forEach((path) => {
        PRELOADED.add(path);
        new Image().src = `assets/img/${path}.webp`;
    });
}

export function preloadBattleArt() {
    const idle = window.requestIdleCallback || ((task) => setTimeout(task, 300));
    idle(() => preload([...Object.keys(SKILL_FX).flatMap(skillArt), "effects/impact", "effects/crit", "effects/dust_dash",
        ...Object.keys(REACTION_ICONS).map((reaction) => `effects/${reaction.toLowerCase()}`), ...WIND_UP.flatMap((step) => step.art)]));
}

export function preloadEnemies(encounter) {
    preload(encounter.enemies.flatMap((enemy) => {
        const code = enemy.code.toLowerCase();
        const poses = Object.values(ENEMY_POSES[enemy.code] || {});
        const phased = poses.some((pose) => pose.includes("phase2"));
        return [`enemies/${code}`, ...(phased ? [`enemies/${code}_phase2`] : []), ...poses.map((pose) => `animations/${pose}`)];
    }));
}

export function moveContext(actor, targets, glow) {
    return {actor, targets, glow, from: fxPoint(actor), points: targets.map(fxPoint).filter(Boolean),
        get to() { return this.points[0]; }};
}

export function playSkillFx(event, targets) {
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

export function playChargeFx(event) {
    const fx = skillFx(event.skill);
    const move = moveContext(event.actor, [], fx?.glow);
    if (REDUCED_MOTION.matches || !move.from) {
        return;
    }
    castCircle(event.actor, move.glow);
    (fx?.charge || WIND_UP).forEach((step) => step(move));
}

export const HIT_STOP = 90;

export function playImpact(target, critical, skill) {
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
