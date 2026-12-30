import {fighter, fxPoint} from "./combat.js";
import {BREATH, ENEMY_SCALE, HERO_AVATARS, ITEM_FALLBACK_ICONS, LEGENDARY_AVATARS, PLAYER, REDUCED_MOTION, WINDED_BELOW} from "./config.js";
import {$, el, state} from "./core.js";
import {spawnFx} from "./fx.js";
import {useWalkSheet} from "./walker.js";

export function legendaryWeapon() {
    const items = state.inventory ? state.inventory.items : [];
    return items.find((item) => item.equipped && item.slot === "WEAPON" && item.rarity === "LEGENDARY");
}

export function renderHeroAvatar() {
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

export function breathe(host, hp, maxHp, boss) {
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

export function facing(actor, target) {
    const from = fxPoint(actor);
    const to = fxPoint(target);
    return from && to && to.x < from.x ? -1 : 1;
}

export function knockBack(target, attacker, critical) {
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

export function setActing(position) {
    document.querySelectorAll("#stage .acting").forEach((node) => node.classList.remove("acting"));
    fighter(position)?.classList.add("acting");
}

export function fall(position) {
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

export function itemIcon(item, size = "") {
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

export function initials(name) {
    return name.split(/\s+/).filter((word) => /^[A-Z]/.test(word)).map((word) => word[0]).join("").slice(0, 2) || "?";
}

export function enemyAvatar(enemy) {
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
