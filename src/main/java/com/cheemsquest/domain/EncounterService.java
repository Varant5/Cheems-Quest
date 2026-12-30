package com.cheemsquest.domain;

import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.attribute.DamageType;
import com.cheemsquest.engine.attribute.Element;
import com.cheemsquest.engine.combat.Battle;
import com.cheemsquest.engine.combat.BattleStatus;
import com.cheemsquest.engine.combat.PerEnemyAi;
import com.cheemsquest.engine.combat.RoundResult;
import com.cheemsquest.engine.combat.Summoner;
import com.cheemsquest.engine.item.ItemEffect;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.ResourcePool;
import com.cheemsquest.engine.model.ResourceType;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.model.StatusType;
import com.cheemsquest.engine.narration.BattleNarrator;
import com.cheemsquest.engine.narration.Beat;
import com.cheemsquest.engine.random.WeightedTable;
import com.cheemsquest.engine.skill.Hit;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.SkillResult;
import com.cheemsquest.engine.skill.SkillType;
import com.cheemsquest.engine.skilltree.PassiveEffect;
import com.cheemsquest.engine.skilltree.Talent;
import com.cheemsquest.engine.world.EncounterGroup;
import com.cheemsquest.persistence.DungeonRun;
import com.cheemsquest.persistence.Encounter;
import com.cheemsquest.persistence.EncounterEnemy;
import com.cheemsquest.persistence.EncounterRepository;
import com.cheemsquest.persistence.Enemy;
import com.cheemsquest.persistence.EnemyRepository;
import com.cheemsquest.persistence.GameCharacter;
import com.cheemsquest.persistence.GameCharacterRepository;
import com.cheemsquest.persistence.InventorySlot;
import com.cheemsquest.persistence.Item;
import com.cheemsquest.persistence.Location;
import com.cheemsquest.persistence.LocationRepository;
import com.cheemsquest.persistence.SpawnEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class EncounterService {

    static final int AMBUSH_DODGE = 30;

    private final EncounterRepository encounters;
    private final GameCharacterRepository characters;
    private final LocationRepository locations;
    private final EnemyRepository enemyTemplates;
    private final RandomGenerator rng;
    private final ApplicationEventPublisher events;
    private final Robbery robbery;

    @Transactional(readOnly = true)
    public EncounterView current(UUID characterId) {
        return findActive(characterId)
                .map(EncounterView::from)
                .orElseThrow(() -> new NotFoundException("No active encounter for character " + characterId));
    }

    @Transactional
    public ActionView act(UUID characterId, SkillType skillType, Integer targetPosition) {
        GameCharacter character = loadCharacter(characterId);
        Encounter encounter = loadActive(characterId);
        if (!skillType.isPlayerSkill()) {
            throw new GameRuleException(character.getName() + " doesn't know " + skillType.skill().name()
                    + ". Much confuse.");
        }
        if (!character.knows(skillType)) {
            throw new GameRuleException(character.getName() + " hasn't learned " + skillType.skill().name()
                    + " yet. Check the skill tree.");
        }
        skillType.skill().requires()
                .filter(requirement -> !character.loadout().satisfies(requirement))
                .ifPresent(requirement -> {
                    throw new GameRuleException(skillType.skill().name() + " needs " + requirement.description()
                            + ". Check your gear.");
                });
        skillType.skill().element()
                .filter(element -> !character.loadout().channels(element))
                .ifPresent(element -> {
                    String name = element.displayName().toLowerCase();
                    String article = "aeiou".indexOf(name.charAt(0)) >= 0 ? "an " : "a ";
                    throw new GameRuleException(skillType.skill().name() + " needs " + article + name
                            + " weapon or off-hand. Check your gear.");
                });
        skillType.skill().blockedBy().ifPresent(blocker -> encounter.statusesOf(Encounter.PLAYER).stream()
                .filter(effect -> effect.type() == blocker)
                .findFirst()
                .ifPresent(effect -> {
                    throw new GameRuleException(character.getName() + " is too drowsy for another "
                            + skillType.skill().name() + ". " + effect.turns()
                            + (effect.turns() == 1 ? " more turn." : " more turns.") + " Much yawn.");
                }));
        boolean releasing = encounter.playerCharge()
                .filter(charge -> charge.skill().equals(skillType.name()))
                .isPresent();
        int rank = Talent.forSkill(skillType).map(character::rankOf).orElse(1);
        int cost = releasing ? 0 : skillType.skill().cost(rank,
                character.percentBonus(PassiveEffect.SPELL_COST_DISCOUNT_PERCENT));
        if (encounter.getPlayerResource() < cost) {
            String resource = character.getCharacterClass().resourcePool().type().displayName().toLowerCase();
            throw new GameRuleException(character.getName() + " needs " + cost + " " + resource + " for "
                    + skillType.skill().name() + " but has only " + encounter.getPlayerResource() + ". Much tired.");
        }
        return playRound(character, encounter, skillType.skill(), targetPosition);
    }

    @Transactional
    public ActionView useItem(UUID characterId, String itemCode) {
        GameCharacter character = loadCharacter(characterId);
        Encounter encounter = loadActive(characterId);
        InventorySlot slot = character.unequippedCopies(itemCode).stream().findFirst()
                .orElseThrow(() -> new NotFoundException("No " + itemCode + " in " + character.getName() + "'s inventory"));
        Item item = slot.getItem();
        if (!item.isConsumable()) {
            throw new GameRuleException(item.getName() + " is not something you can use. Try a skill instead.");
        }
        Skill itemSkill = item.getEffect().inBattle(item.getCode(), item.getName(), item.getEffectPower())
                .orElseThrow(() -> new GameRuleException(item.getName() + " needs a calm moment. Use it outside of a fight."));
        if (item.getEffect() == ItemEffect.HEAL && character.getCurrentHp() >= character.stats().maxHp()) {
            throw new GameRuleException("Already at full HP. Save the " + item.getName() + " for later.");
        }
        if (item.getEffect() == ItemEffect.GUARANTEED_CRIT && encounter.isPlayerLucky()) {
            throw new GameRuleException("Already feeling lucky. Save the " + item.getName() + " for later.");
        }
        ResourcePool pool = character.getCharacterClass().resourcePool();
        Optional<ResourceType> restored = item.getEffect().restoredResource();
        if (restored.isPresent() && restored.get() != pool.type()) {
            throw new GameRuleException(character.getName() + " runs on " + pool.type().displayName().toLowerCase()
                    + ", not " + restored.get().displayName().toLowerCase() + ". Much wrong drink.");
        }
        if (restored.isPresent() && encounter.getPlayerResource() >= pool.max()) {
            throw new GameRuleException("Already full of " + pool.type().displayName().toLowerCase() + ". Save the "
                    + item.getName() + " for later.");
        }
        boolean stunned = encounter.statusesOf(Encounter.PLAYER).stream()
                .anyMatch(effect -> effect.type() == StatusType.STUN);
        if (!stunned) {
            character.removeItem(slot);
        }
        return playRound(character, encounter, itemSkill, null);
    }

    private ActionView playRound(GameCharacter character, Encounter encounter, Skill skill, Integer targetPosition) {
        UUID characterId = character.getId();
        Combatant player = new Combatant(character.getName(), character.stats(), character.getCurrentHp())
                .fueledBy(character.getCharacterClass().resourcePool(), encounter.getPlayerResource())
                .withRanks(character.skillRanks())
                .withDamageBonus(DamageType.PHYSICAL, character.percentBonus(PassiveEffect.PHYSICAL_DAMAGE_PERCENT))
                .withDamageBonus(DamageType.MAGIC, character.percentBonus(PassiveEffect.MAGIC_DAMAGE_PERCENT));
        for (Element element : Element.values()) {
            player.withElementBonus(element, character.percentBonus(PassiveEffect.damageOf(element)));
        }
        for (PassiveEffect effect : PassiveEffect.values()) {
            effect.perk().ifPresent(perk -> player.withPerk(perk, character.percentBonus(effect)));
        }
        if (encounter.isPlayerLucky()) {
            player.bless();
        }
        encounter.playerCharge().ifPresent(player::holdCharge);
        encounter.statusesOf(Encounter.PLAYER).forEach(player::afflict);
        List<Combatant> foes = foesOf(encounter);
        List<Integer> hpBefore = encounter.getEnemies().stream().map(EncounterEnemy::getCurrentHp).toList();
        PerEnemyAi ai = aiFor(encounter, foes);
        List<Enemy> summoned = new ArrayList<>();
        Summoner summoner = code -> {
            Enemy fan = enemyTemplates.findById(code)
                    .orElseThrow(() -> new IllegalStateException("Summoned enemy " + code + " is missing"));
            CombatStats stats = fan.stats().scaled(encounter.getPowerPercent());
            Combatant newcomer = new Combatant(fan.getName(), stats);
            ai.assign(newcomer, fan.ai());
            summoned.add(fan);
            return newcomer;
        };
        Battle battle = new Battle(player, foes, ai, rng, summoner, encounter.isSummonUsed());

        RoundResult round = runRound(battle, skill, foes, targetPosition);
        List<Combatant> fighters = battle.getEnemies();

        encounter.updatePlayerLuck(player.isLucky());
        encounter.updatePlayerResource(player.getResource());
        encounter.updatePlayerCharge(player.getCharge());
        encounter.updateStatuses(Encounter.PLAYER, player.getStatuses());
        character.updateHp(player.getHp());
        summoned.forEach(encounter::addEnemy);
        if (battle.isSummonUsed()) {
            encounter.markSummonUsed();
        }
        for (int i = 0; i < fighters.size(); i++) {
            encounter.updateEnemyHp(i, fighters.get(i).getHp());
            encounter.updateStatuses(i, fighters.get(i).getStatuses());
            encounter.updateCooldowns(i, fighters.get(i).getCooldowns());
            encounter.updateIntent(i, fighters.get(i).getIntent().orElse(null));
        }
        encounter.updateStatus(round.status());

        List<Beat> beats = BattleNarrator.beats(round);
        List<String> log = new ArrayList<>(beats.stream().map(Beat::text).toList());
        switch (round.status()) {
            case VICTORY -> log.add("VICTORY! " + character.getName() + " earns much respect.");
            case DEFEAT -> {
                Location safehouse = character.respawn();
                log.add(character.getName() + " faints and wakes up in " + safehouse.getName()
                        + " with full HP. Much shame.");
            }
            case PLAYER_TURN, ENEMY_TURN -> {
            }
        }

        GameLog rewards = new GameLog();
        round.skillResults().stream()
                .filter(result -> result.user() == player && result.gold() > 0)
                .forEach(result -> {
                    character.addGold(result.gold());
                    rewards.add("Much profit! " + character.getName() + " cashes in " + result.gold() + " gold.");
                });
        for (SkillResult result : round.skillResults()) {
            if (result.user() != player || !result.skill().equals(SkillType.STEAL.name())) {
                continue;
            }
            for (Hit hit : result.hits()) {
                if (hit.inflicted() == null || hit.inflicted().type() != StatusType.ROBBED) {
                    continue;
                }
                int index = IntStream.range(0, fighters.size())
                        .filter(i -> fighters.get(i) == hit.target())
                        .findFirst()
                        .orElseThrow();
                robbery.pickPockets(character, encounter.getEnemies().get(index).getEnemy(), hit.target().getName(),
                        encounter.getDungeonRun(), rewards);
            }
        }
        for (int i = 0; i < fighters.size(); i++) {
            boolean aliveBefore = i >= hpBefore.size() || hpBefore.get(i) > 0;
            if (aliveBefore && !fighters.get(i).isAlive()) {
                Enemy defeated = encounter.getEnemies().get(i).getEnemy();
                events.publishEvent(new EnemyDefeatedEvent(
                        characterId, defeated.getCode(), fighters.get(i).getName(), encounter.enemyExpReward(i), rewards,
                        encounter.getDungeonRun() == null ? null : encounter.getDungeonRun().getId()));
            }
        }
        if (encounter.getDungeonRun() != null && round.status().isOver()) {
            events.publishEvent(new DungeonFightEndedEvent(characterId, encounter.getDungeonRun().getId(),
                    round.status(), rewards));
        }
        log.addAll(rewards.lines());

        return new ActionView(CombatEventView.of(beats, player, fighters), log, round.status(), character.getCurrentHp(), character.stats().maxHp(),
                EncounterView.from(encounter));
    }

    private GameCharacter loadCharacter(UUID characterId) {
        return characters.findById(characterId)
                .orElseThrow(() -> new NotFoundException("Character " + characterId + " not found"));
    }

    private Encounter loadActive(UUID characterId) {
        return findActive(characterId)
                .orElseThrow(() -> new GameRuleException("Nothing to bonk here. Such peace."));
    }

    Optional<Encounter> findActive(UUID characterId) {
        return encounters.findByCharacterIdAndStatus(characterId, BattleStatus.PLAYER_TURN);
    }

    Optional<EncounterView> rollEncounter(GameCharacter character, Location location) {
        if (location.isSafe() || rng.nextDouble() >= location.getEncounterChance()) {
            return Optional.empty();
        }
        WeightedTable.Builder<Enemy> spawnTable = WeightedTable.builder();
        for (SpawnEntry spawn : location.getSpawns()) {
            spawnTable.add(spawn.getEnemy(), spawn.getWeight());
        }
        List<Enemy> group = EncounterGroup.roll(spawnTable.build(), Enemy::isSolo,
                EncounterGroup.maxSizeFor(character.getLevel()), rng);

        Encounter encounter = encounters.save(planOpening(character, ambush(character, new Encounter(character, group))));
        return Optional.of(EncounterView.from(encounter));
    }

    EncounterView startDungeonFight(GameCharacter character, List<Enemy> enemies, DungeonRun run, int powerPercent) {
        Encounter encounter = ambush(character, new Encounter(character, enemies, run, powerPercent));
        return EncounterView.from(encounters.save(planOpening(character, encounter)));
    }

    private Encounter planOpening(GameCharacter character, Encounter encounter) {
        Combatant player = new Combatant(character.getName(), character.stats(), character.getCurrentHp());
        encounter.statusesOf(Encounter.PLAYER).forEach(player::afflict);
        List<Combatant> foes = foesOf(encounter);
        new Battle(player, foes, aiFor(encounter, foes), rng, Summoner.NONE, false).planIntents();
        for (int i = 0; i < foes.size(); i++) {
            encounter.updateIntent(i, foes.get(i).getIntent().orElse(null));
        }
        return encounter;
    }

    private static List<Combatant> foesOf(Encounter encounter) {
        List<String> labels = EncounterView.enemyLabels(encounter);
        return IntStream.range(0, encounter.getEnemies().size())
                .mapToObj(i -> {
                    EncounterEnemy enemy = encounter.getEnemies().get(i);
                    Combatant foe = new Combatant(labels.get(i), encounter.enemyStats(i), enemy.getCurrentHp());
                    encounter.statusesOf(i).forEach(foe::afflict);
                    if (enemy.getEnemy().isBoss()) {
                        foe.asBoss();
                    }
                    encounter.cooldownsOf(i).forEach(foe::restoreCooldown);
                    foe.planIntent(enemy.getIntentSkill());
                    return foe;
                })
                .toList();
    }

    private static Encounter ambush(GameCharacter character, Encounter encounter) {
        int turns = character.percentBonus(PassiveEffect.START_HIDDEN_TURNS);
        if (turns > 0) {
            encounter.updateStatuses(Encounter.PLAYER, List.of(StatusEffect.hidden(turns, AMBUSH_DODGE)));
        }
        return encounter;
    }

    Location homeLocation() {
        return locations.findById(GameRules.HOME_LOCATION)
                .orElseThrow(() -> new IllegalStateException("Home location " + GameRules.HOME_LOCATION + " is missing"));
    }

    private static RoundResult runRound(Battle battle, Skill skill, List<Combatant> foes, Integer targetPosition) {
        try {
            if (targetPosition == null) {
                return battle.act(skill);
            }
            if (targetPosition < 0 || targetPosition >= foes.size()) {
                throw new GameRuleException("There is no enemy at position " + targetPosition + ".");
            }
            return battle.act(skill, foes.get(targetPosition));
        } catch (IllegalArgumentException e) {
            throw new GameRuleException(e.getMessage());
        }
    }

    private static PerEnemyAi aiFor(Encounter encounter, List<Combatant> foes) {
        PerEnemyAi ai = new PerEnemyAi();
        for (int i = 0; i < foes.size(); i++) {
            ai.assign(foes.get(i), encounter.getEnemies().get(i).getEnemy().ai());
        }
        return ai;
    }
}
