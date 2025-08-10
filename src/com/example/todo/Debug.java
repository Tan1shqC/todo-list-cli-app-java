package com.example.todo;


public class Debug {
    private static DebugLevel currentLevel = DebugLevel.LEVEL3; // default to max verbosity

    public static void setLevel(DebugLevel level) {
        currentLevel = level;
    }

    public static void printf(DebugLevel level, String format, Object... args) {
        if (level.value <= currentLevel.value) {
            System.err.printf("[L%d] ".formatted(level.value) + format, args);
        }
    }
}

