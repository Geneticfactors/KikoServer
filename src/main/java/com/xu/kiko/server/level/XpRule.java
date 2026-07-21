package com.xu.kiko.server.level;

/**
 * XP 和等级规则
 * 集中维护等级阈值、经验值来源权重和进度计算
 */
public final class XpRule {
    public static final long XP_PER_FOCUS_MINUTE = 1L;
    public static final long XP_PER_COMPLETED_TASK = 20L;
    public static final long XP_PER_STREAK_DAY = 10L;
    public static final int MAX_STREAK_BONUS_DAYS = 7;
    public static final int MAX_LEVEL = 30;

    private static final long[] LEVEL_THRESHOLDS = {
            0L,
            100L,
            250L,
            450L,
            700L,
            1_000L,
            1_350L,
            1_750L,
            2_200L,
            2_700L,
            3_250L,
            3_850L,
            4_500L,
            5_200L,
            5_950L,
            6_750L,
            7_600L,
            8_500L,
            9_450L,
            10_450L,
            11_550L,
            12_750L,
            14_050L,
            15_450L,
            16_950L,
            18_550L,
            20_250L,
            22_050L,
            23_950L,
            25_950L
    };

    private XpRule() {
    }

    public static long streakBonusXp(int longestStreakDays) {
        return Math.min(Math.max(longestStreakDays, 0), MAX_STREAK_BONUS_DAYS) * XP_PER_STREAK_DAY;
    }

    public static LevelProgress progressFor(long totalXp) {
        long normalizedXp = Math.max(totalXp, 0L);
        int level = levelFor(normalizedXp);
        long currentLevelBaseXp = thresholdFor(level);
        long nextLevelXp = level >= MAX_LEVEL ? currentLevelBaseXp : thresholdFor(level + 1);
        int progressPercent = progressPercent(normalizedXp, level, currentLevelBaseXp, nextLevelXp);
        return new LevelProgress(level, currentLevelBaseXp, nextLevelXp, progressPercent);
    }

    private static int levelFor(long totalXp) {
        int level = 1;
        for (int index = 0; index < LEVEL_THRESHOLDS.length; index++) {
            if (totalXp >= LEVEL_THRESHOLDS[index]) {
                level = index + 1;
            } else {
                break;
            }
        }
        return Math.min(level, MAX_LEVEL);
    }

    private static long thresholdFor(int level) {
        return LEVEL_THRESHOLDS[level - 1];
    }

    private static int progressPercent(long totalXp, int level, long currentLevelBaseXp, long nextLevelXp) {
        if (level >= MAX_LEVEL) {
            return 100;
        }
        long range = nextLevelXp - currentLevelBaseXp;
        long earnedInLevel = totalXp - currentLevelBaseXp;
        return (int) Math.round((earnedInLevel * 100.0) / range);
    }

    public record LevelProgress(
            int level,
            long currentLevelBaseXp,
            long nextLevelXp,
            int progressPercent
    ) {
    }
}