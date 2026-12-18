// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.border;

public interface BorderChangeListener
{
    void onSetSize(final WorldBorder p0, final double p1);
    
    void onLerpSize(final WorldBorder p0, final double p1, final double p2, final long p3, final long p4);
    
    void onSetCenter(final WorldBorder p0, final double p1, final double p2);
    
    void onSetWarningTime(final WorldBorder p0, final int p1);
    
    void onSetWarningBlocks(final WorldBorder p0, final int p1);
    
    void onSetDamagePerBlock(final WorldBorder p0, final double p1);
    
    void onSetSafeZone(final WorldBorder p0, final double p1);
}
