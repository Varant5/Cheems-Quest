import {setEncounter} from "./combat.js";
import {api, guarded, lineTone, log, state} from "./core.js";
import {logDungeonHint} from "./dungeon.js";
import {refreshGame, renderCharacter} from "./game.js";

export async function move(direction) {
    if (!state.character || state.encounter || state.run) {
        return;
    }
    await guarded(async () => {
        const result = await api("POST", `/characters/${state.character.id}/move`, {direction});
        state.arrivedFrom = result.location.code === state.character.location.code ? null : direction;
        state.map = await api("GET", `/characters/${state.character.id}/map`);
        Object.assign(state.character, {location: result.location, hp: result.hp, maxHp: result.maxHp});
        log(result.message, result.encounter ? "bad turn" : "system turn");
        if (!result.encounter) {
            log(result.location.description, "muted");
            logDungeonHint();
        }
        result.log.forEach((line) => log(line, lineTone(line)));
        if (result.log.length) {
            await refreshGame();
        }
        renderCharacter();
        setEncounter(result.encounter);
    });
}

export async function travelTo(destination) {
    if (!state.character || state.encounter || state.run) {
        return;
    }
    await guarded(async () => {
        const result = await api("POST", `/characters/${state.character.id}/travel`, {destination});
        state.map = await api("GET", `/characters/${state.character.id}/map`);
        Object.assign(state.character, {location: result.location, hp: result.hp, maxHp: result.maxHp});
        log(result.message, "system turn");
        log(result.location.description, "muted");
        result.log.forEach((line) => log(line, lineTone(line)));
        if (result.log.length) {
            await refreshGame();
        }
        renderCharacter();
        setEncounter(null);
    });
}
