package com.cheemsquest.engine.narration;

import com.cheemsquest.engine.combat.RoundResult;
import com.cheemsquest.engine.model.BattleEvent;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.PhaseShift;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusTick;
import com.cheemsquest.engine.skill.Hit;
import com.cheemsquest.engine.skill.SkillResult;
import com.cheemsquest.engine.skill.SkillType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class BattleNarrator {

    private BattleNarrator() {
    }

    public static List<String> narrate(RoundResult round) {
        return texts(beats(round));
    }

    public static List<String> narrate(BattleEvent event) {
        return texts(beats(event));
    }

    public static List<Beat> beats(RoundResult round) {
        return round.actions().stream()
                .flatMap(action -> beats(action).stream())
                .toList();
    }

    public static List<Beat> beats(BattleEvent event) {
        return switch (event) {
            case SkillResult result -> skillBeats(result);
            case StatusTick tick -> tickBeats(tick);
            case PhaseShift shift -> List.of(Beat.of(BeatType.PHASE_SHIFT, shift.actor(), shift.announcement()));
            default -> throw new IllegalArgumentException("Unknown battle event " + event);
        };
    }

    private static List<String> texts(List<Beat> beats) {
        return beats.stream().map(Beat::text).toList();
    }

    private static List<Beat> skillBeats(SkillResult result) {
        Combatant user = result.user();
        List<Beat> beats = new ArrayList<>();
        beats.add(Beat.of(BeatType.SKILL, user, user.getName() + " uses " + result.skillName() + "!"));
        for (Hit hit : result.hits()) {
            Combatant target = hit.target();
            String name = target.getName();
            beats.add(switch (hit.outcome()) {
                case MISS -> Beat.on(BeatType.MISS, user, target, 0, name + " dodges. Such dodge.");
                case CRITICAL -> Beat.on(BeatType.CRITICAL, user, target, hit.damage(),
                        "CRITICAL! " + name + " loses " + hit.damage() + " HP.");
                case HIT -> Beat.on(BeatType.HIT, user, target, hit.damage(), name + " loses " + hit.damage() + " HP.");
                case HEAL -> Beat.on(BeatType.HEAL, user, target, hit.damage(),
                        name + " heals " + hit.damage() + " HP. " + healFlavor(result));
                case LUCK -> Beat.on(BeatType.LUCK, user, target, 0,
                        name + " feels lucky. The next attack will crit!");
            });
            if (hit.inflicted() != null) {
                beats.add(new Beat(BeatType.STATUS, user, target, 0, hit.inflicted(), inflicted(name, hit.inflicted())));
            }
            if (hit.outcome().dealsDamage() && hit.damage() > 0 && !target.isAlive()) {
                beats.add(Beat.on(BeatType.DOWN, user, target, 0, name + " is down!"));
            }
        }
        return beats.stream().map(beat -> beat.withSkill(result.skill())).toList();
    }

    private static String healFlavor(SkillResult result) {
        boolean skill = Arrays.stream(SkillType.values()).anyMatch(type -> type.name().equals(result.skill()));
        return skill ? "Much rest." : "Much yum.";
    }

    private static String inflicted(String target, StatusEffect effect) {
        return switch (effect.type()) {
            case POISON -> target + " is poisoned for " + effect.turns() + " turns! Much sick.";
            case STUN -> target + " is stunned! Such dizzy.";
            case DROWSY -> target + " gets drowsy. No more naps "
                    + (effect.turns() == 1 ? "next turn." : "for " + effect.turns() + " turns.");
        };
    }

    private static List<Beat> tickBeats(StatusTick tick) {
        Combatant self = tick.actor();
        String name = self.getName();
        return switch (tick.type()) {
            case POISON -> {
                Beat poison = Beat.on(BeatType.POISON, self, self, tick.damage(),
                        name + " takes " + tick.damage() + " poison damage.");
                yield self.isAlive()
                        ? List.of(poison)
                        : List.of(poison, Beat.on(BeatType.DOWN, self, self, 0, name + " is down!"));
            }
            case STUN -> List.of(Beat.on(BeatType.STUNNED, self, self, 0, name + " is stunned and can't move."));
            case DROWSY -> List.of();
        };
    }
}
