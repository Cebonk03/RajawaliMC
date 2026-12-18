// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.map;

import org.jetbrains.annotations.ApiStatus;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public interface MapView
{
    int getId();
    
    boolean isVirtual();
    
    @NotNull
    Scale getScale();
    
    void setScale(@NotNull final Scale p0);
    
    int getCenterX();
    
    int getCenterZ();
    
    void setCenterX(final int p0);
    
    void setCenterZ(final int p0);
    
    @Nullable
    World getWorld();
    
    void setWorld(@NotNull final World p0);
    
    @NotNull
    List<MapRenderer> getRenderers();
    
    void addRenderer(@NotNull final MapRenderer p0);
    
    boolean removeRenderer(@Nullable final MapRenderer p0);
    
    boolean isTrackingPosition();
    
    void setTrackingPosition(final boolean p0);
    
    boolean isUnlimitedTracking();
    
    void setUnlimitedTracking(final boolean p0);
    
    boolean isLocked();
    
    void setLocked(final boolean p0);
    
    public enum Scale
    {
        CLOSEST(0), 
        CLOSE(1), 
        NORMAL(2), 
        FAR(3), 
        FARTHEST(4);
        
        private byte value;
        
        private Scale(final int value) {
            this.value = (byte)value;
        }
        
        @ApiStatus.Internal
        @Nullable
        public static Scale valueOf(final byte value) {
            switch (value) {
                case 0: {
                    return Scale.CLOSEST;
                }
                case 1: {
                    return Scale.CLOSE;
                }
                case 2: {
                    return Scale.NORMAL;
                }
                case 3: {
                    return Scale.FAR;
                }
                case 4: {
                    return Scale.FARTHEST;
                }
                default: {
                    return null;
                }
            }
        }
        
        @ApiStatus.Internal
        public byte getValue() {
            return this.value;
        }
    }
}
