package com.focuslock.app;

/** Decides whether a recent-usage fallback can be consulted safely. */
final class ForegroundFallback {
    private ForegroundFallback() {}
    static boolean mayQuery(boolean sawForeground, String currentPackage, long now,
                            long lastPauseEvent, long lastFallbackQuery,
                            long staleWindowMs, long queryIntervalMs) {
        return !sawForeground && currentPackage == null
                && now - lastPauseEvent > staleWindowMs
                && now - lastFallbackQuery >= queryIntervalMs;
    }
}
