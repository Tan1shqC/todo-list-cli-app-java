package com.example.todo;

public enum DebugLevel {
        NONE(0),
        LEVEL1(1),
        LEVEL2(2),
        LEVEL3(3);
    
        public final int value;
    
        DebugLevel(int value) {
            this.value = value;
        }
}

