package com.xu.kiko.server.level;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class XpRuleTest {
    @Test
    void progressUsesFixedThresholdsAtBoundaries() {
        assertThat(XpRule.progressFor(0).level()).isEqualTo(1);
        assertThat(XpRule.progressFor(99).level()).isEqualTo(1);
        assertThat(XpRule.progressFor(100).level()).isEqualTo(2);
        assertThat(XpRule.progressFor(700).level()).isEqualTo(5);
        assertThat(XpRule.progressFor(1_000).level()).isEqualTo(6);
    }

    @Test
    void progressPercentRoundsWithinCurrentLevel() {
        XpRule.LevelProgress progress = XpRule.progressFor(860);

        assertThat(progress.level()).isEqualTo(5);
        assertThat(progress.currentLevelBaseXp()).isEqualTo(700);
        assertThat(progress.nextLevelXp()).isEqualTo(1_000);
        assertThat(progress.progressPercent()).isEqualTo(53);
    }

    @Test
    void maxLevelIsCappedAtThirty() {
        XpRule.LevelProgress progress = XpRule.progressFor(50_000);

        assertThat(progress.level()).isEqualTo(30);
        assertThat(progress.currentLevelBaseXp()).isEqualTo(25_950);
        assertThat(progress.nextLevelXp()).isEqualTo(25_950);
        assertThat(progress.progressPercent()).isEqualTo(100);
    }

    @Test
    void streakBonusIsCappedAtSevenDays() {
        assertThat(XpRule.streakBonusXp(0)).isZero();
        assertThat(XpRule.streakBonusXp(3)).isEqualTo(30);
        assertThat(XpRule.streakBonusXp(10)).isEqualTo(70);
    }
}