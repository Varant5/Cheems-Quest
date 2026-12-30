import {ATTRIBUTES, CHARACTER_KEY, HERO_AVATARS, TOKEN_KEY} from "./config.js";
import {$, api, decodeToken, el, guarded, log, show, state, storage} from "./core.js";
import {enterGame} from "./game.js";

export function setAuthMode(mode) {
    state.authMode = mode;
    for (const tab of document.querySelectorAll("#auth .tab")) {
        tab.classList.toggle("active", tab.dataset.mode === mode);
    }
    $("#auth-submit").textContent = mode === "login" ? "Log in" : "Register";
    $("#auth-form").password.autocomplete = mode === "login" ? "current-password" : "new-password";
    $("#auth-form").password.minLength = mode === "login" ? 1 : 8;
    $("#auth-error").textContent = "";
}

export function startSession(token) {
    const claims = decodeToken(token);
    if (!claims || claims.exp * 1000 <= Date.now()) {
        return false;
    }
    state.token = token;
    state.username = claims.username;
    storage.set(TOKEN_KEY, token);
    return true;
}

export function logout(message = "") {
    state.token = null;
    state.username = null;
    state.character = null;
    state.encounter = null;
    storage.remove(TOKEN_KEY);
    storage.remove(CHARACTER_KEY);
    setAuthMode("login");
    $("#auth-error").textContent = message;
    show("auth");
}

export async function submitAuth(event) {
    event.preventDefault();
    const form = event.target;
    await guarded(async () => {
        const path = state.authMode === "login" ? "/auth/login" : "/auth/register";
        const result = await api("POST", path, {username: form.username.value.trim(), password: form.password.value});
        form.password.value = "";
        startSession(result.accessToken);
        await openCharacters();
    }, (error) => {
        $("#auth-error").textContent = error.message;
    });
}

export async function loadClasses() {
    if (!state.classes) {
        state.classes = await api("GET", "/classes");
    }
    return state.classes;
}

export function classOf(code) {
    return (state.classes || []).find((view) => view.code === code);
}

export function attributeLabel(code) {
    const attribute = ATTRIBUTES.find((candidate) => candidate.key === code.toLowerCase());
    return attribute ? attribute.label : code;
}

export function classStats(view) {
    const stats = view.startingStats;
    const attack = stats.magicAttack > stats.physicalAttack ? `MATK ${stats.magicAttack}` : `ATK ${stats.physicalAttack}`;
    return `${stats.maxHp} HP · ${attack} · ${stats.dodgePercent}% dodge`;
}

export function renderClassPicker() {
    const current = $("#create-form").querySelector("input[name=characterClass]:checked");
    const picked = current ? current.value : "WARRIOR";
    $("#class-picker").replaceChildren(...state.classes.map((view) => el("label", {className: "class-card"},
        el("input", {type: "radio", name: "characterClass", value: view.code, checked: view.code === picked}),
        el("img", {className: "avatar class-avatar", src: HERO_AVATARS[view.code], alt: ""}),
        el("strong", {textContent: view.name}),
        el("small", {className: "class-main", textContent: `Main: ${attributeLabel(view.mainAttribute)}`}),
        el("small", {className: "muted", textContent: view.description}),
        el("small", {className: "class-stats", textContent: classStats(view)}))));
}

export async function openCharacters() {
    storage.remove(CHARACTER_KEY);
    state.character = null;
    state.encounter = null;
    $("#characters-error").textContent = "";
    show("characters");
    const [characters] = await Promise.all([api("GET", "/characters"), loadClasses()]);
    renderClassPicker();
    $("#no-characters").hidden = characters.length > 0;
    $("#character-list").replaceChildren(...characters.map((character) => el("li", {},
        el("button", {type: "button", onclick: () => guarded(() => enterGame(character.id), showCharactersError)},
            el("span", {className: "character-entry"},
                el("img", {className: "avatar list-avatar", src: HERO_AVATARS[character.characterClass], alt: ""}),
                el("span", {className: "character-text"},
                    el("strong", {textContent: character.name}),
                    el("small", {
                        className: "muted",
                        textContent: `${classOf(character.characterClass)?.name || character.characterClass} · level ${character.level}`
                    }))),
            el("span", {className: "muted", textContent: character.location.name})))));
}

export function showCharactersError(error) {
    $("#characters-error").textContent = error.message;
}

export async function createCharacter(event) {
    event.preventDefault();
    const name = event.target.name.value.trim();
    const picked = event.target.querySelector("input[name=characterClass]:checked");
    const characterClass = picked ? picked.value : "WARRIOR";
    await guarded(async () => {
        const character = await api("POST", "/characters", {name, characterClass});
        await enterGame(character.id);
    }, showCharactersError);
}

export async function fetchRun(id) {
    try {
        return await api("GET", `/characters/${id}/dungeon`);
    } catch (error) {
        if (error.status === 404) {
            return null;
        }
        if (error.status === 409) {
            log(error.message, "bad");
            return {name: "Collapsed tunnels", seed: "?", status: "ACTIVE", currentRoom: null, outdated: true,
                bag: {gold: 0, items: []}, layers: []};
        }
        throw error;
    }
}
