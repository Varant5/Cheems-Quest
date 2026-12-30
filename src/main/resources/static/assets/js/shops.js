import {classOf} from "./auth.js";
import {myResource} from "./combat.js";
import {RESTORED_RESOURCE} from "./config.js";
import {$, api, el, guarded, log, state} from "./core.js";
import {drawerTitle, syncQuickActions} from "./drawer.js";
import {itemIcon} from "./fighters.js";
import {refreshGame, renderCharacter} from "./game.js";
import {bonusText, gripText, mainAttributeLabel, passiveText, renderInventory, slotLabel} from "./inventory.js";

export function showPanel(panel) {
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

export function effectText(item) {
    switch (item.effect) {
        case "HEAL": return `heals ${item.effectPower} HP`;
        case "PERMANENT_MAIN_ATTRIBUTE": return `+${item.effectPower} ${mainAttributeLabel()} forever`;
        case "GUARANTEED_CRIT": return "next attack crits";
        case "RESTORE_MANA": return `restores ${item.effectPower} mana in a fight`;
        case "RESTORE_STAMINA": return `restores ${item.effectPower} stamina in a fight`;
        default: return "";
    }
}

export function usableByMe(item) {
    const resource = RESTORED_RESOURCE[item.effect];
    if (resource) {
        return resource === myResource();
    }
    return !item.requiredClass || item.requiredClass === state.character.characterClass;
}

export function classTag(item) {
    const resource = RESTORED_RESOURCE[item.effect];
    if (resource) {
        return ` · for ${resource === "MANA" ? "mana" : "stamina"} users only`;
    }
    return item.requiredClass ? ` · ${classOf(item.requiredClass)?.name || item.requiredClass} only` : "";
}

export function itemMeta(item) {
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

export function renderShop(shop) {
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

export function npcCard(npc, name, line, meta) {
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

export function renderHealer() {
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

export async function heal() {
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

export async function buyItem(offer) {
    await guarded(async () => {
        const inventory = await api("POST", `/characters/${state.character.id}/shop/buy`, {code: offer.code, quantity: 1});
        renderInventory(inventory);
        log(`${state.character.name} buys ${offer.name} for ${offer.price} gold.`, "loot");
    });
}

export function ownedCopies(code) {
    const items = state.inventory ? state.inventory.items : [];
    return items.filter((item) => item.code === code && !item.equipped).reduce((sum, item) => sum + item.quantity, 0);
}

export function renderWorkbench(workbench) {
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

export async function craftItem(recipe) {
    await guarded(async () => {
        const result = await api("POST", `/characters/${state.character.id}/workbench/craft`, {code: recipe.code, quantity: 1});
        result.log.forEach((line) => log(line));
        state.workbench = result.workbench;
        await refreshGame();
    });
}

export async function useItem(item) {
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
