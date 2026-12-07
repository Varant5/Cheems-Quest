package com.cheemsquest.engine.hero;

import com.cheemsquest.engine.attribute.Attribute;
import com.cheemsquest.engine.attribute.CombatBonus;
import com.cheemsquest.engine.attribute.CombatStats;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class CharacterClassTest {

    private static CombatStats start(CharacterClass characterClass) {
        return withExtraAgility(characterClass, 0);
    }

    private static CombatStats withExtraAgility(CharacterClass characterClass, int agility) {
        var profile = characterClass.profile();
        return profile.combatStats(profile.startingAttributes().plus(Attribute.AGILITY, agility), CombatBonus.NONE);
    }

    @ParameterizedTest
    @EnumSource(CharacterClass.class)
    void everyClassStartsWithTheSameAttributeBudget(CharacterClass characterClass) {
        assertThat(characterClass.profile().startingAttributes().total()).isEqualTo(16);
        assertThat(characterClass.displayName()).isNotBlank();
        assertThat(characterClass.description()).isNotBlank();
    }

    @Test
    void warriorIsTheSturdyBonker() {
        assertThat(CharacterClass.WARRIOR.mainAttribute()).isEqualTo(Attribute.STRENGTH);
        assertThat(start(CharacterClass.WARRIOR)).isEqualTo(new CombatStats(60, 10, 2, 1, 0, 3, 10));
    }

    @Test
    void mageTradesHpForMagic() {
        assertThat(CharacterClass.MAGE.mainAttribute()).isEqualTo(Attribute.INTELLIGENCE);
        assertThat(start(CharacterClass.MAGE)).isEqualTo(new CombatStats(62, 2, 10, 0, 1, 2, 11));
    }

    @Test
    void rogueHitsWithAgilityAndDodgesMore() {
        assertThat(CharacterClass.ROGUE.mainAttribute()).isEqualTo(Attribute.AGILITY);
        assertThat(start(CharacterClass.ROGUE)).isEqualTo(new CombatStats(58, 10, 2, 0, 0, 4, 12));
    }

    @Test
    void agilityRaisesRogueAttackButNotWarriorAttack() {
        assertThat(withExtraAgility(CharacterClass.ROGUE, 2).physicalAttack()).isEqualTo(14);
        assertThat(withExtraAgility(CharacterClass.WARRIOR, 2).physicalAttack()).isEqualTo(10);
    }
}
