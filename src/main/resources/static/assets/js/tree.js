import {$, api, el, guarded, log, state, svg} from "./core.js";
import {refreshGame} from "./game.js";
import {talentIcon, talentText} from "./skills.js";

export function treePosition(talent, rows) {
    const column = talent.column ?? 2;
    const row = talent.row ?? 5;
    return {x: 10 + column * 20, y: 8 + row * 84 / Math.max(1, rows - 1)};
}

export function linkClass(first, second) {
    const learned = [first, second].filter((talent) => talent.state === "LEARNED").length;
    return learned === 2 ? "learned" : learned === 1 ? "open" : "";
}

export function rankSummary(talent) {
    const rank = Math.max(talent.rank, 1);
    const next = talent.rankBonuses?.[rank - 1];
    const upcoming = rank < talent.maxRank
        ? ` Next rank: +${talent.rankDamagePercent ?? 10}% damage${next ? `, ${next}` : ""}.`
        : " Max rank.";
    return ` Rank ${rank} / ${talent.maxRank}.${upcoming}`;
}

export function renderTree() {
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

export function openTree() {
    if (!state.skillTree) {
        return;
    }
    renderTree();
    $("#tree-dialog").showModal();
}

export function toggleTree() {
    if ($("#tree-dialog").open) {
        $("#tree-dialog").close();
    } else {
        openTree();
    }
}

export async function resetTree() {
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

export async function learnTalent(talent) {
    if (!confirm(`Learn ${talent.name}? ${talentText(talent)}. Skill points can't be refunded.`)) {
        return;
    }
    await guarded(async () => {
        state.skillTree = await api("POST", `/characters/${state.character.id}/skill-tree/learn`, {talent: talent.code});
        log(`${state.character.name} learns ${talent.name}! Much smart.`, "level");
        await refreshGame();
    });
}

export function rankPips(talent) {
    const pips = Array.from({length: talent.maxRank}, (_, index) =>
        el("span", {className: `rank-pip${index < talent.rank ? " filled" : ""}`}));
    return el("span", {className: "rank-pips", ariaLabel: `Rank ${talent.rank} of ${talent.maxRank}`}, ...pips);
}

export async function upgradeTalent(talent) {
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
