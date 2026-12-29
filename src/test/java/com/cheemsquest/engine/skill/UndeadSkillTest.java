package com.cheemsquest.engine.skill;

import com.cheemsquest.engine.ConstantRandom;
import com.cheemsquest.engine.FixedRandom;
import com.cheemsquest.engine.attribute.CombatStats;
import com.cheemsquest.engine.model.Combatant;
import com.cheemsquest.engine.model.StatusEffect;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UndeadSkillTest {

    private final Combatant skeleton = new Combatant("Skeleton Doge", CombatStats.basic(75, 20, 6));
    private final Combatant cheems = new Combatant("Cheems", CombatStats.basic(80, 10, 2));

    @Test
    void raiseDeadCallsASkeletonWithoutHurtingAnyone() {
        Combatant lich = new Combatant("Lich Doge", CombatStats.basic(350, 26, 7));

        SkillResult result = new RaiseDead().use(lich, List.of(lich), ConstantRandom.NEUTRAL);

        assertThat(new RaiseDead().summons()).contains("SKELETON_DOGE");
        assertThat(new RaiseDead().targeting()).isEqualTo(Targeting.SELF);
        assertThat(result.hits()).isEmpty();
    }

    @Test
    void boneBonkHitsHarderThanAPlainBonk() {
        int bonk = new Bonk().use(skeleton, List.of(cheems), ConstantRandom.NEUTRAL).hits().getFirst().damage();
        Combatant fresh = new Combatant("Cheems", CombatStats.basic(80, 10, 2));

        int bone = new BoneBonk().use(skeleton, List.of(fresh), ConstantRandom.NEUTRAL).hits().getFirst().damage();

        assertThat(bone).isGreaterThan(bonk);
    }

    @Test
    void wristTossSometimesStuns() {
        Hit hit = new WristToss().use(skeleton, List.of(cheems), FixedRandom.of(0.5, 0.1)).hits().getFirst();

        assertThat(hit.inflicted()).isEqualTo(StatusEffect.stun(1));
        assertThat(cheems.getStatuses()).containsExactly(StatusEffect.stun(1));
    }

    @Test
    void wristTossUsuallyJustHurts() {
        Hit hit = new WristToss().use(skeleton, List.of(cheems), FixedRandom.of(0.5, 0.9)).hits().getFirst();

        assertThat(hit.damage()).isPositive();
        assertThat(hit.inflicted()).isNull();
        assertThat(cheems.getStatuses()).isEmpty();
    }
}
