package com.cheemsquest.persistence;

import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.combat.BattleStatus;
import com.cheemsquest.engine.dungeon.Room;
import com.cheemsquest.engine.model.Charge;
import com.cheemsquest.engine.model.StatusEffect;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Entity
@Table(name = "encounter")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Encounter {

    public static final int PLAYER = -1;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "character_id")
    private GameCharacter character;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private BattleStatus status;

    @ElementCollection
    @CollectionTable(name = "encounter_enemy", joinColumns = @JoinColumn(name = "encounter_id"))
    @OrderColumn(name = "position")
    private List<EncounterEnemy> enemies = new ArrayList<>();

    @Getter(AccessLevel.NONE)
    @ElementCollection
    @CollectionTable(name = "encounter_status", joinColumns = @JoinColumn(name = "encounter_id"))
    private List<EncounterStatus> statuses = new ArrayList<>();

    @Getter(AccessLevel.NONE)
    @ElementCollection
    @CollectionTable(name = "encounter_cooldown", joinColumns = @JoinColumn(name = "encounter_id"))
    private List<EncounterCooldown> cooldowns = new ArrayList<>();

    @Column(name = "summon_used", nullable = false)
    private boolean summonUsed;

    @Column(name = "player_lucky", nullable = false)
    private boolean playerLucky;

    @Column(name = "player_resource", nullable = false)
    private int playerResource;

    @Column(name = "player_charge_skill", length = 32)
    private String playerChargeSkill;

    @Column(name = "player_charge_stage", nullable = false)
    private int playerChargeStage;

    @Column(name = "player_charge_stored", nullable = false)
    private int playerChargeStored;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dungeon_run_id")
    private DungeonRun dungeonRun;

    @Column(name = "power_percent", nullable = false)
    private int powerPercent;

    public Encounter(GameCharacter character, List<Enemy> enemies) {
        this(character, enemies, null, Room.BASE_POWER);
    }

    public Encounter(GameCharacter character, List<Enemy> enemies, DungeonRun dungeonRun, int powerPercent) {
        if (enemies.isEmpty()) {
            throw new IllegalArgumentException("encounter needs at least one enemy");
        }
        this.character = character;
        this.status = BattleStatus.PLAYER_TURN;
        this.dungeonRun = dungeonRun;
        this.powerPercent = powerPercent;
        this.playerResource = character.getCharacterClass().resourcePool().max();
        enemies.forEach(enemy -> this.enemies.add(new EncounterEnemy(enemy, enemy.stats().scaled(powerPercent).maxHp())));
        this.startedAt = Instant.now();
    }

    public CombatStats enemyStats(int position) {
        return enemies.get(position).getEnemy().stats().scaled(powerPercent);
    }

    public int enemyExpReward(int position) {
        return CombatStats.scale(enemies.get(position).getEnemy().getExpReward(), powerPercent);
    }

    public void updateEnemyHp(int position, int hp) {
        enemies.get(position).setCurrentHp(hp);
    }

    public void updateIntent(int position, String skill) {
        enemies.get(position).setIntentSkill(skill);
    }

    public List<StatusEffect> statusesOf(int combatant) {
        return statuses.stream()
                .filter(status -> status.getCombatant() == combatant)
                .map(EncounterStatus::toEffect)
                .toList();
    }

    public void updateStatuses(int combatant, List<StatusEffect> effects) {
        statuses.removeIf(status -> status.getCombatant() == combatant);
        effects.forEach(effect -> statuses.add(new EncounterStatus(combatant, effect)));
    }

    public void addEnemy(Enemy enemy) {
        enemies.add(new EncounterEnemy(enemy, enemy.stats().scaled(powerPercent).maxHp()));
    }

    public Map<String, Integer> cooldownsOf(int combatant) {
        Map<String, Integer> remaining = new HashMap<>();
        cooldowns.stream()
                .filter(cooldown -> cooldown.getCombatant() == combatant)
                .forEach(cooldown -> remaining.put(cooldown.getSkill(), cooldown.getTurns()));
        return remaining;
    }

    public void updateCooldowns(int combatant, Map<String, Integer> remaining) {
        cooldowns.removeIf(cooldown -> cooldown.getCombatant() == combatant);
        remaining.forEach((skill, turns) -> cooldowns.add(new EncounterCooldown(combatant, skill, turns)));
    }

    public void markSummonUsed() {
        this.summonUsed = true;
    }

    public Optional<Charge> playerCharge() {
        return playerChargeSkill == null
                ? Optional.empty()
                : Optional.of(new Charge(playerChargeSkill, playerChargeStage, playerChargeStored));
    }

    public void updatePlayerCharge(Optional<Charge> charge) {
        this.playerChargeSkill = charge.map(Charge::skill).orElse(null);
        this.playerChargeStage = charge.map(Charge::stage).orElse(0);
        this.playerChargeStored = charge.map(Charge::stored).orElse(0);
    }

    public void updatePlayerResource(int resource) {
        this.playerResource = resource;
    }

    public void updatePlayerLuck(boolean lucky) {
        this.playerLucky = lucky;
    }

    public void updateStatus(BattleStatus newStatus) {
        this.status = newStatus;
        if (newStatus.isOver()) {
            this.endedAt = Instant.now();
        }
    }
}
