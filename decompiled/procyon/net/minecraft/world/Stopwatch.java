// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

record Stopwatch(long creationTime, long accumulatedElapsedTime) {
    public Stopwatch(final long creationTime) {
        this(creationTime, 0L);
    }
    
    public long elapsedMilliseconds(final long time) {
        final long l = time - this.creationTime;
        return this.accumulatedElapsedTime + l;
    }
    
    public double elapsedSeconds(final long time) {
        return this.elapsedMilliseconds(time) / 1000.0;
    }
}
