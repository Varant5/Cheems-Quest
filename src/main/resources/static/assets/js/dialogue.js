import {REDUCED_MOTION, TYPE_DELAY} from "./config.js";
import {$, api, el, guarded, log, state} from "./core.js";
import {refreshGame} from "./game.js";

export async function talkTo(npc) {
    await guarded(async () => {
        const view = await api("POST", `/characters/${state.character.id}/npcs/${npc}/talk`);
        const dialog = $("#talk-dialog");
        if (!dialog.open) {
            dialog.showModal();
        }
        showDialogue(view);
    });
}

export async function answerNpc(view, choice) {
    await guarded(async () => {
        const next = await api("POST", `/characters/${state.character.id}/npcs/${view.npc}/answer`,
            {node: view.node, choice: choice.index});
        next.log.forEach((line) => log(line));
        if (next.log.length) {
            await refreshGame();
        }
        if (next.node) {
            showDialogue(next);
        } else {
            $("#talk-dialog").close();
        }
    });
}

export function showDialogue(view) {
    const close = () => $("#talk-dialog").close();
    $("#talk-portrait").src = `assets/img/npc/${view.npc.toLowerCase()}_portrait.webp`;
    $("#talk-name").textContent = view.name;
    const answers = view.ended
        ? [{text: "Leave", onclick: close}]
        : view.choices.map((choice) => ({text: choice.text, onclick: () => answerNpc(view, choice)}));
    $("#talk-choices").replaceChildren(...answers.map((answer, index) => el("li", {},
        el("button", {type: "button", className: "talk-choice", onclick: answer.onclick},
            el("span", {className: "talk-key", textContent: `${index + 1}.`}),
            el("span", {textContent: answer.text})))));
    typeLine($("#talk-line"), view.line, $("#talk-choices"));
}

export function typeLine(target, text, after) {
    clearInterval(state.typing);
    const segments = text.split(/(\*[^*]+\*)/).filter(Boolean).map((part) => {
        const emote = part.length > 2 && part.startsWith("*") && part.endsWith("*");
        return {node: el(emote ? "em" : "span"), text: emote ? part.slice(1, -1) : part};
    });
    target.replaceChildren(...segments.map((segment) => segment.node));
    const dialog = target.closest("dialog");
    const finish = () => {
        clearInterval(state.typing);
        state.typing = null;
        segments.forEach((segment) => {
            segment.node.textContent = segment.text;
        });
        dialog.classList.remove("speaking");
        after.hidden = false;
    };
    target.onclick = finish;
    if (REDUCED_MOTION.matches) {
        finish();
        return;
    }
    after.hidden = true;
    dialog.classList.add("speaking");
    let index = 0;
    let shown = 0;
    state.typing = setInterval(() => {
        const segment = segments[index];
        if (!segment) {
            finish();
            return;
        }
        shown++;
        segment.node.textContent = segment.text.slice(0, shown);
        if (shown >= segment.text.length) {
            index++;
            shown = 0;
        }
    }, TYPE_DELAY);
}
