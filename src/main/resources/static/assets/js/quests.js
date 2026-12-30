import {OBJECTIVE_VERBS} from "./config.js";
import {$, el, state} from "./core.js";

export const QUEST_FILTERS = {
    active: {label: "Active", statuses: ["READY", "ACTIVE"], empty: "No quests in progress. Look for a ! over an NPC."},
    available: {label: "Available", statuses: ["AVAILABLE", "LOCKED"], empty: "Nobody you met has work. Much explore."},
    completed: {label: "Completed", statuses: ["COMPLETED"], empty: "Nothing finished yet. Such fresh."},
    all: {label: "All", statuses: ["READY", "ACTIVE", "AVAILABLE", "LOCKED", "COMPLETED"], empty: "No quests known yet."}
};

export function renderQuests(quests) {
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
