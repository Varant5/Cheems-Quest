package com.cheemsquest.engine.item;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoadoutTest {

    private static Loadout holding(OffHandKind kind) {
        return new Loadout(false, Optional.of(kind));
    }

    @Test
    void twoHandedWeaponMeetsOnlyItsOwnRequirement() {
        Loadout greatBonk = new Loadout(true, Optional.empty());

        assertThat(greatBonk.satisfies(GearRequirement.TWO_HANDED_WEAPON)).isTrue();
        assertThat(greatBonk.satisfies(GearRequirement.SHIELD)).isFalse();
        assertThat(greatBonk.satisfies(GearRequirement.OFF_HAND_BLADE)).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
            "SHIELD, SHIELD, true",
            "TOME, SHIELD, false",
            "DAGGER, OFF_HAND_BLADE, true",
            "HIDDEN_BLADE, OFF_HAND_BLADE, true",
            "ORB, OFF_HAND_BLADE, false",
            "SHIELD, TWO_HANDED_WEAPON, false"
    })
    void offHandKindDecidesWhatIsMet(OffHandKind kind, GearRequirement requirement, boolean met) {
        assertThat(holding(kind).satisfies(requirement)).isEqualTo(met);
    }

    @Test
    void emptyPawsMeetNothing() {
        for (GearRequirement requirement : GearRequirement.values()) {
            assertThat(Loadout.EMPTY.satisfies(requirement)).isFalse();
            assertThat(requirement.description()).startsWith("a");
        }
    }

    @Test
    void twoHandedWeaponLeavesNoPawForAnOffHand() {
        assertThatThrownBy(() -> new Loadout(true, Optional.of(OffHandKind.SHIELD)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Loadout(false, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void onlyDaggersAndHiddenBladesAreBlades() {
        assertThat(OffHandKind.DAGGER.isBlade()).isTrue();
        assertThat(OffHandKind.HIDDEN_BLADE.isBlade()).isTrue();
        assertThat(OffHandKind.SHIELD.isBlade()).isFalse();
        assertThat(OffHandKind.HIDDEN_BLADE.displayName()).isEqualTo("Hidden blade");
    }
}
