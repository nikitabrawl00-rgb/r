package com.example.fakecheck;

public final class FakeCheckState {
    public enum Phase { OFF, RUNNING, FROZEN }

    public static final int DEFAULT_SECONDS = 600;

    private static Phase phase = Phase.OFF;
    private static long endAtMillis = 0L;
    private static int totalSeconds = 0;
    private static int frozenRemaining = 0;

    private FakeCheckState() {
    }

    public static Phase getPhase() {
        return phase;
    }

    public static void start(int seconds) {
        int clamped = Math.max(5, seconds);
        phase = Phase.RUNNING;
        totalSeconds = clamped;
        endAtMillis = System.currentTimeMillis() + clamped * 1000L;
    }

    public static void freeze() {
        if (phase != Phase.RUNNING) {
            return;
        }
        frozenRemaining = remainingSeconds();
        phase = Phase.FROZEN;
    }

    public static void off() {
        phase = Phase.OFF;
    }

    public static void add(int seconds) {
        int clamped = Math.max(1, seconds);
        switch (phase) {
            case RUNNING -> {
                endAtMillis += clamped * 1000L;
                totalSeconds += clamped;
            }
            case FROZEN -> {
                frozenRemaining += clamped;
                totalSeconds += clamped;
            }
            case OFF -> start(clamped);
        }
    }

    public static int remainingSeconds() {
        return switch (phase) {
            case OFF -> 0;
            case FROZEN -> Math.max(0, frozenRemaining);
            case RUNNING -> {
                long ms = endAtMillis - System.currentTimeMillis();
                yield (int) Math.max(0L, (ms + 999L) / 1000L);
            }
        };
    }

    public static float progress() {
        if (totalSeconds <= 0) {
            return 0.0f;
        }
        return 1.0f - ((float) remainingSeconds() / (float) totalSeconds);
    }
}
