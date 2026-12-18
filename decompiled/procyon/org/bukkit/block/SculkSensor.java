// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

public interface SculkSensor extends TileState
{
    int getLastVibrationFrequency();
    
    void setLastVibrationFrequency(final int p0);
    
    int getListenerRange();
    
    void setListenerRange(final int p0);
}
