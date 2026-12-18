/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

public record Stopwatch(long creationTime, long accumulatedElapsedTime) {
    private static transient /* synthetic */ String dFqcWBaBOf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Stopwatch(long creationTime) {
        this(creationTime, 0L);
    }

    public long elapsedMilliseconds(long time) {
        long l = time - this.creationTime;
        return this.accumulatedElapsedTime + l;
    }

    public double elapsedSeconds(long time) {
        return (double)this.elapsedMilliseconds(time) / 1000.0;
    }
}

