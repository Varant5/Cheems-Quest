import {combatStatRows} from "./attributes.js";
import {attributeLabel, classOf} from "./auth.js";
import {renderCombatItems} from "./combat.js";
import {ITEM_FALLBACK_ICONS, OFF_HAND_KINDS, PASSIVE_TEXT, RARITY_ORDER, RESTORED_RESOURCE, SLOT_LABELS, SLOT_ORDER} from "./config.js";
import {$, api, el, guarded, log, state} from "./core.js";
import {itemIcon} from "./fighters.js";
import {renderCharacter} from "./game.js";
import {classTag, itemMeta, renderShop, renderWorkbench, usableByMe, useItem} from "./shops.js";
import {updateSkillLocks} from "./skills.js";

export const BONUS_LABELS = [
    ["maxHp", "HP"], ["physicalAttack", "ATK"], ["magicAttack", "MATK"],
    ["physicalDefense", "DEF"], ["magicDefense", "MDEF"],
    ["strength", "STR"], ["agility", "AGI"], ["intelligence", "INT"], ["vitality", "VIT"], ["luck", "LUCK"]
];

export function mainAttributeLabel() {
    return attributeLabel(state.character.stats.mainAttribute);
}

export function bonusText(bonus) {
    return BONUS_LABELS
        .filter(([stat]) => bonus[stat])
        .map(([stat, label]) => `${bonus[stat] > 0 ? "+" : ""}${bonus[stat]} ${label}`)
        .join(" ");
}

export function renderInventory(inventory) {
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

export function itemKind(item) {
    return item.slot ? "gear" : item.effect ? "usable" : item.keyItem ? "key" : "materials";
}

export function itemKey(item) {
    return `${item.code}:${item.equipped}`;
}

export function selectedItem(items) {
    const key = state.selectedItem;
    if (!key) {
        return null;
    }
    const code = key.split(":")[0];
    return items.find((item) => itemKey(item) === key) || items.find((item) => item.code === code) || null;
}

export function selectItem(item) {
    state.selectedItem = item && state.selectedItem !== itemKey(item) ? itemKey(item) : null;
    renderInventoryPanel();
}

export function renderInventoryPanel() {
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

export function statCompare(item, items) {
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

export function clashes(item, other) {
    const bothPaws = (weapon, offHand) => weapon.twoHanded && offHand.slot === "OFF_HAND";
    return other.slot === item.slot || bothPaws(item, other) || bothPaws(other, item);
}

export function passiveAmount(item, effect) {
    const passive = (item.passives || []).find((candidate) => candidate.effect === effect);
    return passive ? passive.amount : 0;
}

export function passiveText(item) {
    return (item.passives || []).map((passive) => PASSIVE_TEXT[passive.effect]?.(passive.amount)).filter(Boolean).join(", ");
}

export function slotLabel(slot) {
    return SLOT_LABELS[slot] || slot;
}

export function gripText(item) {
    if (item.slot === "WEAPON" && "twoHanded" in item) {
        return item.twoHanded ? "two-handed" : "one-handed";
    }
    return item.offHandKind ? OFF_HAND_KINDS[item.offHandKind] || item.offHandKind : null;
}

export function itemDetails(item, items) {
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

export async function sellItem(item, quantity) {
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

export async function toggleItem(item) {
    await guarded(async () => {
        const action = item.equipped ? "unequip" : "equip";
        const inventory = await api("POST", `/characters/${state.character.id}/inventory/${item.id}/${action}`);
        renderInventory(inventory);
        log(`${state.character.name} ${item.equipped ? "takes off" : "puts on"} ${item.name}.`, "loot");
    });
}
