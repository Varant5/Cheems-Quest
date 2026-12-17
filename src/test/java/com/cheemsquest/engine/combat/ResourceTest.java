package com.cheemsquest.engine.combat;

import com.cheemsquest.engine.ConstantRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.ResourcePool;
import com.cheemsquest.engine.model.ResourceType;
import com.cheemsquest.engine.model.StatusEffect;
import com.cheemsquest.engine.skill.Bonk;
import com.cheemsquest.engine.skill.ManaNap;
import com.cheemsquest.engine.skill.Skill;
import com.cheemsquest.engine.skill.SuchFireball;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResourceTest {

    private static final Skill BONK = new Bonk();
    private static final Skill FIREBALL = new SuchFireball();
    private static final ResourcePool MANA = ResourcePool.mana(100, 10);

    private static Combatant wizard(int mana) {
        return new Combatant("Wizard", CombatStats.basic(100, 20, 2)).fueledBy(MANA, mana);
    }

    private static Combatant dummy() {
        return new Combatant("Training Doge", CombatStats.basic(1000, 1, 0));
    }

    private static Battle battle(Combatant player, Combatant enemy) {
        return new Battle(player, List.of(enemy), (foe, target, rng) -> BONK, ConstantRandom.NEUTRAL);
    }

    @Test
    void castingSpendsTheCostAndTheTurnRegenerates() {
        Combatant wizard = wizard(100);
        Combatant dummy = dummy();

        battle(wizard, dummy).act(FIREBALL, dummy);

        assertThat(wizard.getResource()).isEqualTo(100 - FIREBALL.cost() + 10);
    }

    @Test
    void regenerationNeverOverflowsThePool() {
        Combatant wizard = wizard(95);
        Combatant dummy = dummy();

        battle(wizard, dummy).act(BONK, dummy);

        assertThat(wizard.getResource()).isEqualTo(100);
    }

    @Test
    void cannotCastWithoutEnoughMana() {
        Combatant wizard = wizard(FIREBALL.cost() - 1);
        Combatant dummy = dummy();
        Battle battle = battle(wizard, dummy);

        assertThatThrownBy(() -> battle.act(FIREBALL, dummy)).isInstanceOf(IllegalStateException.class);
        assertThat(wizard.getResource()).isEqualTo(FIREBALL.cost() - 1);
    }

    @Test
    void freeBasicAttackStillWorksWhenDrained() {
        Combatant wizard = wizard(0);
        Combatant dummy = dummy();

        battle(wizard, dummy).act(BONK, dummy);

        assertThat(dummy.getHp()).isLessThan(1000);
        assertThat(wizard.getResource()).isEqualTo(10);
    }

    @Test
    void stunnedTurnCostsNothingButStillRegenerates() {
        Combatant wizard = wizard(50);
        wizard.afflict(StatusEffect.stun(1));
        Combatant dummy = dummy();

        battle(wizard, dummy).act(FIREBALL, dummy);

        assertThat(dummy.getHp()).isEqualTo(1000);
        assertThat(wizard.getResource()).isEqualTo(60);
    }

    @Test
    void manaNapRefillsMana() {
        Combatant wizard = wizard(10);
        Combatant dummy = dummy();

        battle(wizard, dummy).act(new ManaNap(), dummy);

        assertThat(wizard.getResource()).isEqualTo(10 + 40 + 10);
    }

    @Test
    void combatantsWithoutAPoolIgnoreCosts() {
        Combatant enemy = dummy();

        assertThat(enemy.canAfford(1000)).isTrue();
        enemy.spend(50);
        assertThat(enemy.getPool()).isEmpty();
        assertThat(enemy.regenerate()).isZero();
    }

    @Test
    void poolRejectsAStartingValueOutsideItsRange() {
        Combatant wizard = new Combatant("Wizard", CombatStats.basic(100, 20, 2));

        assertThatThrownBy(() -> wizard.fueledBy(MANA, 101)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> wizard.fueledBy(MANA, -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void mageUsesManaWhileFightersUseStamina() {
        assertThat(CharacterClass.MAGE.resourcePool().type()).isEqualTo(ResourceType.MANA);
        assertThat(CharacterClass.WARRIOR.resourcePool().type()).isEqualTo(ResourceType.STAMINA);
        assertThat(CharacterClass.ROGUE.resourcePool().type()).isEqualTo(ResourceType.STAMINA);
    }
}
