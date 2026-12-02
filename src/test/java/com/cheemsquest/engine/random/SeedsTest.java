package com.cheemsquest.engine.random;

import org.junit.jupiter.api.Test;

import java.util.DoubleSummaryStatistics;
import java.util.Random;
import java.util.function.LongToDoubleFunction;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

class SeedsTest {

    @Test
    void mixIsAFixedFunction() {
        assertThat(Seeds.mix(0L)).isEqualTo(0xE220A8397B1DCDAFL);
        assertThat(Seeds.mix(42L)).isEqualTo(Seeds.mix(42L));
    }

    @Test
    void neighbouringSeedsStartFarApart() {
        double plainSpread = spread(seed -> new Random(seed).nextDouble());
        double mixedSpread = spread(seed -> Seeds.random(seed).nextDouble());

        assertThat(plainSpread).isLessThan(0.02);
        assertThat(mixedSpread).isGreaterThan(0.9);
    }

    private static double spread(LongToDoubleFunction firstRoll) {
        DoubleSummaryStatistics rolls = LongStream.range(0, 100).mapToDouble(firstRoll).summaryStatistics();
        return rolls.getMax() - rolls.getMin();
    }
}
