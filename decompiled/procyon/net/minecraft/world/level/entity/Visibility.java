// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import net.minecraft.server.level.FullChunkStatus;

public enum Visibility
{
    HIDDEN(false, false), 
    TRACKED(true, false), 
    TICKING(true, true);
    
    private final boolean accessible;
    private final boolean ticking;
    
    private Visibility(final boolean accessible, final boolean ticking) {
        this.accessible = accessible;
        this.ticking = ticking;
    }
    
    public boolean isTicking() {
        return this.ticking;
    }
    
    public boolean isAccessible() {
        return this.accessible;
    }
    
    public static Visibility fromFullChunkStatus(final FullChunkStatus fullChunkStatus) {
        if (fullChunkStatus.isOrAfter(FullChunkStatus.ENTITY_TICKING)) {
            return Visibility.TICKING;
        }
        return fullChunkStatus.isOrAfter(FullChunkStatus.FULL) ? Visibility.TRACKED : Visibility.HIDDEN;
    }
}
