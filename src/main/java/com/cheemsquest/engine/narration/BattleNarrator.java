package com.cheemsquest.engine.narration;

import com.cheemsquest.engine.combat.RoundResult;
import com.cheemsquest.engine.model.BattleEvent;
import com.cheemsquest.engine.model.ChargeBroken;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.ExtraAction;
import com.cheemsquest.engine.model.PhaseShift;
import com.cheemsquest.engine.model.Reflection;
import com.cheemsquest.engine.model.ReactionSplash;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusTick;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.model.Summon;
import com.cheemsquest.engine.skill.Hit;
import com.cheemsquest.engine.skill.Reaction;
import com.cheemsquest.engine.skill.SkillResult;
import com.cheemsquest.engine.skill.SkillType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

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
        Set<Object> lethal = lethalBlows(round.actions());
        return round.actions().stream()
                .flatMap(action -> beats(action, lethal::contains).stream())
                .toList();
    }

    public static List<Beat> beats(BattleEvent event) {
        return beats(event, blow -> switch (blow) {
            case Hit hit -> !hit.target().isAlive();
            case StatusTick tick -> !tick.actor().isAlive();
            case Reflection reflection -> !reflection.target().isAlive();
            case ReactionSplash splash -> !splash.target().isAlive();
            default -> false;
        });
    }

    private static Set<Object> lethalBlows(List<BattleEvent> events) {
        Map<Combatant, Object> lastBlow = new IdentityHashMap<>();
        for (BattleEvent event : events) {
            if (event instanceof SkillResult result) {
                result.hits().stream()
                        .filter(hit -> hit.outcome().dealsDamage() && hit.damage() > 0)
                        .forEach(hit -> lastBlow.put(hit.target(), hit));
            } else if (event instanceof StatusTick tick && tick.damage() > 0) {
                lastBlow.put(tick.actor(), tick);
            } else if (event instanceof ReactionSplash splash && splash.damage() > 0) {
                lastBlow.put(splash.target(), splash);
            } else if (event instanceof Reflection reflection && reflection.damage() > 0) {
                lastBlow.put(reflection.target(), reflection);
            }
        }
        Set<Object> lethal = Collections.newSetFromMap(new IdentityHashMap<>());
        lastBlow.forEach((combatant, blow) -> {
            if (!combatant.isAlive()) {
                lethal.add(blow);
            }
        });
        return lethal;
    }

    private static List<Beat> beats(BattleEvent event, Predicate<Object> lethal) {
        return switch (event) {
            case SkillResult result -> skillBeats(result, lethal);
            case StatusTick tick -> tickBeats(tick, lethal);
            case PhaseShift shift -> List.of(Beat.of(BeatType.PHASE_SHIFT, shift.actor(), shift.announcement()));
            case Summon summon -> summonBeats(summon);
            case ExtraAction extra -> List.of(Beat.of(BeatType.EXTRA_TURN, extra.actor(),
                    extra.actor().getName() + " is warmed up and moves again!"));
            case Reflection reflection -> reflectionBeats(reflection, lethal);
            case ReactionSplash splash -> splashBeats(splash, lethal);
            case ChargeBroken broken -> List.of(Beat.of(BeatType.CHARGE_BROKEN, broken.actor(),
                    broken.actor().getName() + " loses focus. " + skillName(broken.skill()) + " fizzles out."));
            default -> throw new IllegalArgumentException("Unknown battle event " + event);
        };
    }

    private static List<String> texts(List<Beat> beats) {
        return beats.stream().map(Beat::text).toList();
    }

    private static List<Beat> skillBeats(SkillResult result, Predicate<Object> lethal) {
        Combatant user = result.user();
        List<Beat> beats = new ArrayList<>();
        beats.add(result.charging()
                ? Beat.of(BeatType.CHARGE, user, user.getName() + " winds up " + result.skillName() + "...")
                : Beat.of(BeatType.SKILL, user, user.getName() + " uses " + result.skillName() + "!"));
        for (Hit hit : result.hits()) {
            Combatant target = hit.target();
            String name = target.getName();
            Beat main = switch (hit.outcome()) {
                case MISS -> Beat.on(BeatType.MISS, user, target, 0, name + " dodges. Such dodge.");
                case CRITICAL -> Beat.on(BeatType.CRITICAL, user, target, hit.damage(),
                        "CRITICAL! " + name + " loses " + hit.damage() + " HP.");
                case HIT -> Beat.on(BeatType.HIT, user, target, hit.damage(), name + " loses " + hit.damage() + " HP.");
                case HEAL -> Beat.on(BeatType.HEAL, user, target, hit.damage(),
                        name + " heals " + hit.damage() + " HP. " + healFlavor(result));
                case LUCK -> Beat.on(BeatType.LUCK, user, target, 0,
                        name + " feels lucky. The next attack will crit!");
                case RESTORE -> Beat.on(BeatType.RESTORE, user, target, hit.damage(),
                        name + " restores " + hit.damage() + " "
                                + target.getPool().map(pool -> pool.type().displayName()).orElse("energy")
                                + ". Much refresh.");
                case BLINDED -> Beat.on(BeatType.MISS, user, target, 0,
                        user.getName() + " can't see a thing and misses " + name + ".");
                case EFFECT -> null;
            };
            if (main != null) {
                beats.add(main);
            }
            if (hit.reaction() != null) {
                beats.add(Beat.on(BeatType.REACTION, user, target, 0, reacted(name, hit.reaction()))
                        .reacting(hit.reaction().name()));
            }
            if (hit.inflicted() != null) {
                beats.add(new Beat(BeatType.STATUS, user, target, 0, hit.inflicted(), inflicted(name, hit.inflicted())));
            }
            if (hit.outcome().dealsDamage() && hit.damage() > 0 && lethal.test(hit)) {
                beats.add(Beat.on(BeatType.DOWN, user, target, 0, name + " is down!"));
            }
        }
        return beats.stream().map(beat -> beat.withSkill(result.skill())).toList();
    }

    private static String skillName(String code) {
        return Arrays.stream(SkillType.values())
                .filter(type -> type.name().equals(code))
                .map(type -> type.skill().name())
                .findFirst()
                .orElse(code);
    }

    private static String healFlavor(SkillResult result) {
        if (SkillType.PROTEIN_SHAKE.name().equals(result.skill())) {
            return "Much protein. Very gains.";
        }
        boolean skill = Arrays.stream(SkillType.values()).anyMatch(type -> type.name().equals(result.skill()));
        return skill ? "Much rest." : "Much yum.";
    }

    private static String inflicted(String target, StatusEffect effect) {
        return switch (effect.type()) {
            case POISON -> target + " is poisoned for " + effect.turns() + " turns! Much sick.";
            case STUN -> target + " is stunned! Such dizzy.";
            case DROWSY -> target + " gets drowsy. No more naps "
                    + (effect.turns() == 1 ? "next turn." : "for " + effect.turns() + " turns.");
            case BLIND -> target + " is blinded by the flash! The next attack will miss.";
            case BLEED -> target + " is bleeding: " + effect.power() + " damage per turn!";
            case VULNERABLE -> target + " is wide open! The next hit on it will crit.";
            case PUMPED -> target + " is PUMPED! The next hit will hurt " + effect.power() + "% more.";
            case SHADES -> target + " puts on shades. Much cool. No more flashes for " + effect.turns() + " turns.";
            case ROBBED -> target + " suddenly feels much lighter. Such empty pockets.";
            case BURN -> target + " catches fire: " + effect.power() + " damage per turn! Much hot.";
            case WET -> target + " is soaked. Such drip.";
            case SLOW -> target + " is slowed down. Dodging is much harder.";
            case SHOCKED -> target + " is shocked! " + effect.power() + "% chance to twitch instead of acting.";
            case ARMOR_SHRED -> target + "'s armor is shredded: " + effect.power() + "% less physical defense.";
            case MELTED -> target + "'s resistances melt away by " + effect.power() + "%.";
            case HIDDEN -> target + " hides in the shadows. Much sneak.";
            case PROTECTED -> target + " is protected: " + effect.power() + "% less damage taken.";
            case REFLECT -> target + " will reflect " + effect.power() + "% of the damage back.";
            case RAGE -> target + " is ENRAGED: " + effect.power() + "% more damage for " + effect.turns()
                    + (effect.turns() == 1 ? " turn." : " turns.");
            case HASTE -> target + " speeds up! Two moves per turn for the next " + effect.power()
                    + (effect.power() == 1 ? " turn." : " turns.");
            case BONUS_ACTION -> target + " gets one more move.";
        };
    }

    private static String reacted(String target, Reaction reaction) {
        return switch (reaction) {
            case SHOCK -> "SHOCK! Lightning races through the water.";
            case STEAM -> "Steam! Fire and water cancel out on " + target + ". Less damage, much fog.";
            case OVERLOAD -> "OVERLOAD! Fire and lightning explode around " + target + ".";
            case MUD -> "Mud! " + target + " is stuck in the mud. Dodging is much harder.";
            case MAGMA -> "MAGMA! The ground melts under " + target + ".";
            case BLUE_FLAME -> "BLUE FLAME! " + target + " burns hotter than ever.";
            case ISOLATION -> "Isolation! The earth grounds the lightning on " + target + ". Much less zap.";
        };
    }

    private static List<Beat> splashBeats(ReactionSplash splash, Predicate<Object> lethal) {
        Combatant target = splash.target();
        String how = Reaction.SHOCK.name().equals(splash.reaction())
                ? " is zapped through the water and loses "
                : " is caught in the blast and loses ";
        Beat hurt = Beat.on(BeatType.REACTION, splash.actor(), target, splash.damage(),
                target.getName() + how + splash.damage() + " HP.").reacting(splash.reaction());
        return !lethal.test(splash)
                ? List.of(hurt)
                : List.of(hurt, Beat.on(BeatType.DOWN, splash.actor(), target, 0, target.getName() + " is down!"));
    }

    private static List<Beat> reflectionBeats(Reflection reflection, Predicate<Object> lethal) {
        Combatant attacker = reflection.target();
        Beat bounce = Beat.on(BeatType.HIT, reflection.actor(), attacker, reflection.damage(),
                attacker.getName() + " takes " + reflection.damage() + " reflected damage.");
        return !lethal.test(reflection)
                ? List.of(bounce)
                : List.of(bounce, Beat.on(BeatType.DOWN, attacker, attacker, 0, attacker.getName() + " is down!"));
    }

    private static List<Beat> tickBeats(StatusTick tick, Predicate<Object> lethal) {
        Combatant self = tick.actor();
        String name = self.getName();
        return switch (tick.type()) {
            case POISON -> {
                Beat poison = Beat.on(BeatType.POISON, self, self, tick.damage(),
                        name + " takes " + tick.damage() + " poison damage.");
                yield !lethal.test(tick)
                        ? List.of(poison)
                        : List.of(poison, Beat.on(BeatType.DOWN, self, self, 0, name + " is down!"));
            }
            case BLEED -> {
                Beat bleed = Beat.on(BeatType.BLEED, self, self, tick.damage(),
                        name + " bleeds for " + tick.damage() + " HP.");
                yield !lethal.test(tick)
                        ? List.of(bleed)
                        : List.of(bleed, Beat.on(BeatType.DOWN, self, self, 0, name + " is down!"));
            }
            case BURN -> {
                Beat burn = Beat.on(BeatType.BURN, self, self, tick.damage(),
                        name + " burns for " + tick.damage() + " HP.");
                yield !lethal.test(tick)
                        ? List.of(burn)
                        : List.of(burn, Beat.on(BeatType.DOWN, self, self, 0, name + " is down!"));
            }
            case STUN -> List.of(Beat.on(BeatType.STUNNED, self, self, 0, name + " is stunned and can't move."));
            case SHOCKED -> List.of(Beat.on(BeatType.STUNNED, self, self, 0, name + " twitches from the shock and can't act."));
            case DROWSY, BLIND, VULNERABLE, SHADES, PUMPED, ROBBED, WET, SLOW, ARMOR_SHRED, MELTED, HIDDEN, PROTECTED,
                 REFLECT, RAGE, HASTE, BONUS_ACTION -> List.of();
        };
    }

    private static List<Beat> summonBeats(Summon summon) {
        Combatant caller = summon.actor();
        Combatant fan = summon.summoned();
        StatusEffect stun = fan.getStatuses().stream()
                .filter(effect -> effect.type() == StatusType.STUN)
                .findFirst()
                .orElse(StatusEffect.stun(1));
        boolean risen = SkillType.RAISE_DEAD.name().equals(summon.skill());
        String arrival = risen
                ? fan.getName() + " claws its way out of the floor!"
                : fan.getName() + " spots the livestream and joins the fight!";
        String dazed = risen
                ? fan.getName() + " is still putting its bones back together and can't move."
                : fan.getName() + " is starstruck by " + caller.getName() + " and can't move.";
        return List.of(
                Beat.on(BeatType.SUMMON, caller, fan, 0, arrival).withSkill(summon.skill()),
                new Beat(BeatType.STATUS, caller, fan, 0, stun, dazed));
    }
}
