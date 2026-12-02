package foundationgames.enhancedblockentities.util;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;

import java.util.Calendar;

public enum DateUtil {;
    private static boolean isChristmasCached = false;
    private static long lastCheckTime = 0;

    public static boolean isChristmas() {
        long now = System.currentTimeMillis();
        if (now - lastCheckTime > 60000L) {
            lastCheckTime = now;
            Calendar calendar = Calendar.getInstance();
            isChristmasCached = calendar.get(Calendar.MONTH) + 1 == 12
                    && calendar.get(Calendar.DAY_OF_MONTH) >= 24
                    && calendar.get(Calendar.DAY_OF_MONTH) <= 26;
        }
        String cfg = EnhancedBlockEntities.CONFIG.christmasChests;
        if ("forced".equals(cfg)) return true;
        if ("disabled".equals(cfg)) return false;
        return isChristmasCached;
    }
}
