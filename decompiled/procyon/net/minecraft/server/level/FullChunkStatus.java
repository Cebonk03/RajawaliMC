// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.world.level.entity.Visibility;

public enum FullChunkStatus
{
    INACCESSIBLE(Visibility.HIDDEN, false, true, false, false, false), 
    FULL(Visibility.TRACKED, true, true, true, false, false), 
    BLOCK_TICKING(Visibility.TRACKED, true, true, true, true, false), 
    ENTITY_TICKING(Visibility.TICKING, true, true, true, true, true);
    
    public final int ordinal;
    public final Visibility visibility;
    public final boolean isAccessible;
    public final boolean isOrAfterInaccessible;
    public final boolean isOrAfterFull;
    public final boolean isOrAfterBlockTicking;
    public final boolean isOrAfterEntityTicking;
    
    private FullChunkStatus(final Visibility visibility, final boolean isAccessible, final boolean isOrAfterInaccessible, final boolean isOrAfterFull, final boolean isOrAfterBlockTicking, final boolean isOrAfterEntityTicking) {
        this.ordinal = this.ordinal();
        this.visibility = visibility;
        this.isAccessible = isAccessible;
        this.isOrAfterInaccessible = isOrAfterInaccessible;
        this.isOrAfterFull = isOrAfterFull;
        this.isOrAfterBlockTicking = isOrAfterBlockTicking;
        this.isOrAfterEntityTicking = isOrAfterEntityTicking;
    }
    
    public boolean isOrAfter(final FullChunkStatus status) {
        return this.ordinal >= status.ordinal;
    }
}
