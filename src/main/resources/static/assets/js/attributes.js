import {classOf} from "./auth.js";
import {ATTRIBUTES, ELEMENTS} from "./config.js";
import {$, api, el, guarded, log, state} from "./core.js";
import {refreshGame} from "./game.js";

export function attributeIcon(attribute) {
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

export function pendingTotal() {
    return Object.values(state.pendingPoints).reduce((sum, points) => sum + points, 0);
}

export function planPoint(key, delta) {
    state.pendingPoints[key] = Math.max(0, (state.pendingPoints[key] || 0) + delta);
    renderAttributes();
}

export function attributeEffect(attribute) {
    const view = classOf(state.character.characterClass);
    return view ? view.attributeEffects[attribute.key.toUpperCase()] : "";
}

export function attributeRow(attribute, view, left, inFight) {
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

export function combatStatRows(view) {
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

export function gearStatRows(stats) {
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

export function renderAttributes() {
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

export function openAttributes() {
    if (!state.attributes) {
        return;
    }
    renderAttributes();
    $("#attr-dialog").showModal();
}

export function toggleAttributes() {
    if ($("#attr-dialog").open) {
        $("#attr-dialog").close();
    } else {
        openAttributes();
    }
}

export async function trainAttributes() {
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

export async function resetAttributes() {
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
