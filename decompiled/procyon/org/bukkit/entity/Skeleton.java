// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

public interface Skeleton extends AbstractSkeleton
{
    boolean isConverting();
    
    int getConversionTime();
    
    void setConversionTime(final int p0);
    
    int inPowderedSnowTime();
    
    @Deprecated(since = "1.11")
    public enum SkeletonType
    {
        NORMAL, 
        WITHER, 
        STRAY, 
        BOGGED, 
        PARCHED;
    }
}
