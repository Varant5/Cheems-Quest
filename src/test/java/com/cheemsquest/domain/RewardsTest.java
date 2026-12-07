package com.cheemsquest.domain;

import com.cheemsquest.engine.attribute.Attributes;
import com.cheemsquest.engine.hero.CharacterClass;
import com.cheemsquest.engine.skilltree.Talent;
import com.cheemsquest.persistence.GameCharacter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RewardsTest {

    private final GameCharacter cheems = new GameCharacter(null, "Cheems", CharacterClass.WARRIOR, null);
    private final GameLog log = new GameLog();

    private void trainLuck(int points) {
        cheems.gainExperience(2750);
        cheems.allocate(new Attributes(0, 0, 0, 0, points));
    }

    @Test
    void startingLuckIsTooSmallForSmallPurses() {
        Rewards.grantGold(cheems, 8, log);

        assertThat(cheems.luckRewardPercent()).isEqualTo(1);
        assertThat(cheems.getGold()).isEqualTo(8);
        assertThat(log.lines()).containsExactly("Cheems finds 8 gold.");
    }

    @Test
    void luckAddsAPercentOfTheGoldRoundedDown() {
        trainLuck(18);

        Rewards.grantGold(cheems, 105, log);

        assertThat(cheems.luckRewardPercent()).isEqualTo(10);
        assertThat(cheems.getGold()).isEqualTo(115);
        assertThat(log.lines()).containsExactly("Cheems finds 115 gold (+10 luck).");
    }

    @Test
    void luckStacksWithTheWealthTalent() {
        trainLuck(18);
        cheems.learn(Talent.SUCH_WEALTH);

        Rewards.grantGold(cheems, 50, log);

        assertThat(cheems.getGold()).isEqualTo(60);
        assertThat(log.lines()).containsExactly("Cheems finds 60 gold (+5 talent bonus, +5 luck).");
    }
}
