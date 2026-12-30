import {act, markSkillMatchups} from "./combat.js";
import {ELEMENT_DAMAGE, FIRST_ITEM_KEY, GEAR_REQUIREMENTS, PASSIVE_TEXT, SKILL_BLOCKERS, TALENT_ICONS} from "./config.js";
import {$, el, state} from "./core.js";
import {setBar} from "./game.js";

export function talentIcon(code, size = "") {
    const fallback = el("span", {
        className: `item-icon talent-icon placeholder ${size}`,
        textContent: TALENT_ICONS[code] || "✨",
        ariaHidden: "true"
    });
    const image = el("img", {
        className: `item-icon talent-icon ${size}`,
        src: `assets/img/skills/${code.toLowerCase()}.webp`,
        alt: "",
        loading: "lazy"
    });
    image.onerror = () => image.replaceWith(fallback);
    return image;
}

export function talentText(talent) {
    if (talent.active) {
        const requirement = GEAR_REQUIREMENTS[talent.requires];
        const element = elementRequirement(talent.element);
        return [talent.detail, requirement ? `Needs ${requirement.text}.` : null, element ? `Needs ${element.text}.` : null]
            .filter(Boolean).join(" ");
    }
    const text = PASSIVE_TEXT[talent.effect];
    return text ? text(talent.amount) : "";
}

export function learnedSkills() {
    const talents = state.skillTree ? state.skillTree.talents : [];
    return talents.filter((talent) => talent.active && talent.state === "LEARNED");
}

export function renderSkills() {
    $("#skills").replaceChildren(...learnedSkills().map((talent, index) => {
        const button = el("button", {
                type: "button",
                className: "skill",
                title: talentText(talent),
                onclick: () => act(talent.code)
            },
            el("span", {className: "skill-title"},
                index < FIRST_ITEM_KEY - 1 ? el("kbd", {textContent: String(index + 1)}) : null,
                talentIcon(talent.code, "small"),
                el("span", {textContent: talent.name})),
            el("small", {textContent: talent.hint || ""}),
            talent.cost ? skillCost(talent.cost) : null);
        button.dataset.code = talent.code;
        button.dataset.cost = talent.cost || 0;
        button.dataset.requires = talent.requires || "";
        button.dataset.element = talent.element || "";
        button.dataset.title = button.title;
        return button;
    }));
    updateSkillLocks();
    markSkillMatchups();
}

export function skillBlock(code) {
    const blocker = SKILL_BLOCKERS[code];
    const statuses = state.encounter ? state.encounter.playerStatuses : [];
    return blocker ? statuses.find((status) => status.type === blocker) : null;
}

export function skillCost(cost) {
    const type = (state.skillTree?.resource || "").toLowerCase();
    return el("span", {className: `skill-cost ${type}`, textContent: `${cost} ${type}`});
}

export function renderResource() {
    const resource = state.encounter ? state.encounter.resource : null;
    $("#resource-meter").hidden = !resource;
    if (!resource) {
        return;
    }
    const type = resource.type.toLowerCase();
    $("#resource-name").textContent = type.charAt(0).toUpperCase() + type.slice(1);
    $("#resource-text").textContent = `${resource.current} / ${resource.max}`;
    $("#resource-bar").className = `fill ${type}`;
    setBar("#resource-bar", resource.current, resource.max);
}

export function loadout() {
    const items = state.inventory ? state.inventory.items : [];
    const worn = (slot) => items.find((item) => item.equipped && item.slot === slot);
    const elements = [worn("WEAPON"), worn("OFF_HAND")]
        .flatMap((item) => item?.passives || [])
        .map((passive) => ELEMENT_DAMAGE[passive.effect])
        .filter(Boolean);
    return {
        twoHanded: Boolean(worn("WEAPON")?.twoHanded),
        offHand: worn("OFF_HAND")?.offHandKind || null,
        elements: new Set(elements)
    };
}

export function elementRequirement(element) {
    if (!element) {
        return null;
    }
    const name = element.toLowerCase();
    const article = "aeiou".includes(name.charAt(0)) ? "an" : "a";
    return {text: `${article} ${name} weapon or off-hand`, met: (loadout) => loadout.elements.has(element)};
}

export function missingGear(requires, element) {
    const current = loadout();
    return [GEAR_REQUIREMENTS[requires], elementRequirement(element)]
        .find((requirement) => requirement && !requirement.met(current)) || null;
}

export function updateSkillLocks() {
    const resource = state.encounter ? state.encounter.resource : null;
    const charge = state.encounter ? state.encounter.charge : null;
    for (const button of document.querySelectorAll("#skills .skill")) {
        const block = skillBlock(button.dataset.code);
        const gear = missingGear(button.dataset.requires, button.dataset.element);
        const charging = Boolean(charge) && charge.skill === button.dataset.code;
        const short = !charging && Boolean(resource) && resource.current < Number(button.dataset.cost);
        button.disabled = Boolean(block) || Boolean(gear) || short;
        button.classList.toggle("needs-gear", Boolean(gear));
        button.classList.toggle("charging", charging && !charge.ready);
        button.classList.toggle("charged", charging && charge.ready);
        button.title = gear
            ? `Needs ${gear.text}. Check your gear.`
            : block
            ? `Too sleepy (${block.turns} turn${block.turns === 1 ? "" : "s"})`
            : short
                ? `Not enough ${resource.type.toLowerCase()} (${resource.current} / ${button.dataset.cost})`
                : charging
                    ? (charge.ready ? "Release!" : `Charging ${charge.stage} / ${charge.turns}`)
                    : charge
                        ? `${button.dataset.title} (breaks your charge)`
                        : button.dataset.title;
    }
}
