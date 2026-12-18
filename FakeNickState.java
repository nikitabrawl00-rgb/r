package com.example.fakecheck;

public final class FakeNickState {
    private static String nickname = null;

    private FakeNickState() {
    }

    public static void set(String value) {
        nickname = (value == null || value.isBlank()) ? null : value;
    }

    public static void reset() {
        nickname = null;
    }

    public static String get() {
        return nickname;
    }
}
