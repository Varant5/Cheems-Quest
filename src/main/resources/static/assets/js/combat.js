import {renderAttributes} from "./attributes.js";
import {classOf} from "./auth.js";
import {AURA_PARTS, BEAT_DELAYS, ELEMENTS, ENEMY_IDLE, ENEMY_POSES, ENEMY_SCALE, FIRST_ITEM_KEY, FX_TARGET_BEATS, LASTING_STATUSES, PLAYER, POSE_DURATION, REDUCED_MOTION, RESTORED_RESOURCE, STATUS_ICONS} from "./config.js";
import {$, api, el, guarded, lineTone, log, state} from "./core.js";
import {renderCombatScene, renderDungeon} from "./dungeon.js";
import {breathe, enemyAvatar, fall, itemIcon, knockBack, setActing} from "./fighters.js";
import {FX_MOTIONS, REACTION_ICONS, fxAnchor, playChargeFx, playImpact, playSkillFx, popFx, preloadEnemies, spawnFx} from "./fx.js";
import {refreshGame, renderCharacter} from "./game.js";
import {renderInventory} from "./inventory.js";
import {renderLocation} from "./scene.js";
import {effectText} from "./shops.js";
import {renderResource, skillBlock, updateSkillLocks} from "./skills.js";
import {renderTree} from "./tree.js";

export function enemyNames(encounter) {
    return encounter.enemies.filter((enemy) => enemy.hp > 0).map((enemy) => enemy.name).join(" and ");
}

export function setEncounter(encounter) {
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

export function playEntrance() {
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

export async function celebrate(result) {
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

export function statusBadges(statuses) {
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

export function renderAuras(host, statuses) {
    if (!host) {
        return;
    }
    host.querySelector(".auras")?.remove();
    statuses.forEach((status) => addAura(host, status.type));
}

export function addAura(host, type) {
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

export function statusIcon(type) {
    const fallback = el("span", {className: "status-icon placeholder", textContent: STATUS_ICONS[type].icon, ariaHidden: "true"});
    const image = el("img", {className: "status-icon", src: `assets/img/statuses/${type.toLowerCase()}.webp`, alt: ""});
    image.onerror = () => image.replaceWith(fallback);
    return image;
}

export function renderEnemies() {
    $("#enemies").replaceChildren(...state.encounter.enemies.map(enemyCard));
    markSkillMatchups();
}

export function resistanceBadges(resistances) {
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

export function markSkillMatchups() {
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

const INTENT_LOOKS = {
    ATTACK: {icon: "⚔️", verb: "attacks with"},
    AFFLICT: {icon: "⚔️", verb: "attacks with"},
    BOOST: {icon: "✨", verb: "powers up with"},
    SUMMON: {icon: "📣", verb: "calls for help with"}
};

export function intentChip(enemy) {
    if (enemy.hp <= 0) {
        return null;
    }
    const stunned = (enemy.statuses || []).some((status) => status.type === "STUN");
    if (!enemy.intent) {
        return stunned
            ? el("span", {className: "intent intent-stunned", title: `${enemy.name} is stunned and will lose its next turn`},
                el("span", {className: "intent-icon", textContent: "💫", ariaHidden: "true"}),
                el("span", {className: "intent-name", textContent: "Stunned"}))
            : null;
    }
    const look = INTENT_LOOKS[enemy.intent.kind] || INTENT_LOOKS.ATTACK;
    const icon = enemy.intent.kind === "AFFLICT" && enemy.intent.status
        ? statusIcon(enemy.intent.status)
        : el("span", {className: "intent-icon", textContent: look.icon, ariaHidden: "true"});
    const effect = enemy.intent.status ? ` (${enemy.intent.status.toLowerCase().replace("_", " ")})` : "";
    return el("span", {
            className: `intent intent-${enemy.intent.kind.toLowerCase()}`,
            title: `Next turn ${enemy.name} ${look.verb} ${enemy.intent.name}${effect}`
        },
        icon,
        el("span", {className: "intent-name", textContent: enemy.intent.name}));
}

export function enemyCard(enemy) {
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
        intentChip(enemy),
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

export async function act(skill) {
    if (!state.encounter || skillBlock(skill)) {
        return;
    }
    const body = {skill};
    if (skill !== "BONKING_SPIN" && state.target !== null) {
        body.target = state.target;
    }
    await guarded(() => playAction(body));
}

export async function actWithItem(item) {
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

export function pause(ms) {
    const scale = REDUCED_MOTION.matches ? 0.3 : 1;
    return new Promise((resolve) => setTimeout(resolve, ms * scale));
}

export function fighter(position) {
    return position === PLAYER
        ? $("#stage-hero")
        : document.querySelector(`#enemies li[data-position="${position}"] .enemy`);
}

export function replay(element, className) {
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

export function animateAvatar(position, className) {
    const host = fighter(position);
    replay(host && host.querySelector(".avatar"), className);
}

export function floatText(position, text, kind) {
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

export function showHp(position, hp) {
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

export function changeHp(hp, position, delta) {
    const value = Math.max(0, hp.get(position) + delta);
    hp.set(position, value);
    showHp(position, value);
}

export function beatTargets(events, index) {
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

export function fxPoint(position) {
    const avatar = fighter(position)?.querySelector(".avatar");
    if (!avatar) {
        return null;
    }
    const box = avatar.getBoundingClientRect();
    const layer = $("#stage-fx").getBoundingClientRect();
    return {x: box.left + box.width / 2 - layer.left, y: box.top + box.height / 2 - layer.top, size: box.width};
}

export function poseKey(enemyCode, key, phase) {
    const poses = ENEMY_POSES[enemyCode];
    return poses && (poses[`${key}@${phase}`] || poses[key]);
}

export function strikePose(position, enemy, key, duration = POSE_DURATION) {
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

export function playBeat(event, hp, result, index) {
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

export async function animateRound(result) {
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

export async function playAction(body) {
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

export function showRunSummary(run, outcome, lines) {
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

export function combatItems() {
    const items = state.inventory ? state.inventory.items : [];
    return items.filter((item) => item.effect === "HEAL" || item.effect === "GUARANTEED_CRIT"
        || (RESTORED_RESOURCE[item.effect] && RESTORED_RESOURCE[item.effect] === myResource()));
}

export function myResource() {
    return state.character ? classOf(state.character.characterClass)?.resource : undefined;
}

export function renderCombatItems() {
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
