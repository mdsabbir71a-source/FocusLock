package com.focuslock.app;

public final class ForegroundFallbackTest {
    private static void expect(boolean actual, boolean expected, String scenario) {
        if (actual != expected) throw new AssertionError(scenario);
    }
    public static void main(String[] args) {
        long now=10000L, stale=3000L, interval=1250L;
        expect(ForegroundFallback.mayQuery(false,"unselected.app",now,0,0,stale,interval),false,
                "known foreground app must not be overwritten");
        expect(ForegroundFallback.mayQuery(true,null,now,0,0,stale,interval),false,
                "new window event must win over usage fallback");
        expect(ForegroundFallback.mayQuery(false,null,now,9000L,0,stale,interval),false,
                "recent pause must not resurrect old foreground");
        expect(ForegroundFallback.mayQuery(false,null,now,6000L,0,stale,interval),true,
                "fallback allowed after pause settles");
        expect(ForegroundFallback.mayQuery(false,null,now,0,9500L,stale,interval),false,
                "fallback must remain rate limited");
        System.out.println("Foreground fallback checks passed");
    }
}
