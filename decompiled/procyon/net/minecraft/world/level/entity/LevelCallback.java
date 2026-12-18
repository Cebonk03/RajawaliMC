// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

public interface LevelCallback<T>
{
    void onCreated(final T p0);
    
    void onDestroyed(final T p0);
    
    void onTickingStart(final T p0);
    
    void onTickingEnd(final T p0);
    
    void onTrackingStart(final T p0);
    
    void onTrackingEnd(final T p0);
    
    void onSectionChange(final T p0);
}
