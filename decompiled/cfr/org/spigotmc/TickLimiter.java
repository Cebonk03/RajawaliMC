/*
 * Decompiled with CFR 0.152.
 */
package org.spigotmc;

public class TickLimiter {
    private final int maxTime;
    private long startTime;
    private static transient /* synthetic */ String pmNWMJDnOE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TickLimiter(int maxTime) {
        this.maxTime = maxTime;
    }

    public void initTick() {
        this.startTime = System.currentTimeMillis();
    }

    public boolean shouldContinue() {
        long remaining = System.currentTimeMillis() - this.startTime;
        return remaining < (long)this.maxTime;
    }
}

