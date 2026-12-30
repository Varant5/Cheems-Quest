import {replay} from "./combat.js";
import {$, state} from "./core.js";
import {dungeonHere, renderEntrance} from "./dungeon.js";
import {showPanel} from "./shops.js";

export function focusPanel(panel) {
    openDrawer(panel);
    replay($(".drawer-card"), "spotlight");
}

export function currentPanel() {
    return ["inventory", "quests", "shop", "workbench", "healer"].find((panel) => !$(`#${panel}`).hidden);
}

export function openDrawer(panel) {
    showPanel(panel);
    $("#drawer").hidden = false;
    $("#drawer-backdrop").hidden = false;
    syncQuickActions();
}

export function closeDrawer() {
    if ($("#drawer").hidden) {
        return;
    }
    $("#drawer").hidden = true;
    $("#drawer-backdrop").hidden = true;
    syncQuickActions();
}

export function drawerTitle(panel) {
    const location = state.character?.location;
    return {
        inventory: "🎒 Inventory",
        quests: "📜 Quests",
        shop: `🏪 ${location?.shopkeeper || "Shopkeeper Doge"}`,
        workbench: "🔨 Workbench",
        healer: "🍵 Monk Doge"
    }[panel] || "";
}

export function toggleDrawer(panel) {
    if (!$("#drawer").hidden && currentPanel() === panel) {
        closeDrawer();
    } else {
        openDrawer(panel);
    }
}

export function syncQuickActions() {
    const open = !$("#drawer").hidden;
    const panel = currentPanel();
    for (const button of document.querySelectorAll(".quick-action[data-panel]")) {
        const active = open && button.dataset.panel === panel;
        button.classList.toggle("active", active);
        button.setAttribute("aria-pressed", String(active));
    }
}

export function toggleLog(open = !$("#log-panel").classList.contains("open")) {
    $("#log-panel").classList.toggle("open", open);
    $("#log-toggle").setAttribute("aria-expanded", String(open));
    $("#log").scrollTop = $("#log").scrollHeight;
}

export function focusEntrance() {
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

export function closeDialogs(...selectors) {
    for (const selector of selectors) {
        if ($(selector).open) {
            $(selector).close();
        }
    }
}
