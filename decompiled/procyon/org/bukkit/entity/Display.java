// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Color;
import org.joml.Matrix4f;
import org.jetbrains.annotations.NotNull;
import org.bukkit.util.Transformation;

public interface Display extends Entity
{
    @NotNull
    Transformation getTransformation();
    
    void setTransformation(@NotNull final Transformation p0);
    
    void setTransformationMatrix(@NotNull final Matrix4f p0);
    
    int getInterpolationDuration();
    
    void setInterpolationDuration(final int p0);
    
    int getTeleportDuration();
    
    void setTeleportDuration(final int p0);
    
    float getViewRange();
    
    void setViewRange(final float p0);
    
    float getShadowRadius();
    
    void setShadowRadius(final float p0);
    
    float getShadowStrength();
    
    void setShadowStrength(final float p0);
    
    float getDisplayWidth();
    
    void setDisplayWidth(final float p0);
    
    float getDisplayHeight();
    
    void setDisplayHeight(final float p0);
    
    int getInterpolationDelay();
    
    void setInterpolationDelay(final int p0);
    
    @NotNull
    Billboard getBillboard();
    
    void setBillboard(@NotNull final Billboard p0);
    
    @Nullable
    Color getGlowColorOverride();
    
    void setGlowColorOverride(@Nullable final Color p0);
    
    @Nullable
    Brightness getBrightness();
    
    void setBrightness(@Nullable final Brightness p0);
    
    public enum Billboard
    {
        FIXED, 
        VERTICAL, 
        HORIZONTAL, 
        CENTER;
    }
    
    public static class Brightness
    {
        private final int blockLight;
        private final int skyLight;
        
        public Brightness(final int blockLight, final int skyLight) {
            Preconditions.checkArgument(0 <= blockLight && blockLight <= 15, "Block brightness out of range: %s", blockLight);
            Preconditions.checkArgument(0 <= skyLight && skyLight <= 15, "Sky brightness out of range: %s", skyLight);
            this.blockLight = blockLight;
            this.skyLight = skyLight;
        }
        
        public int getBlockLight() {
            return this.blockLight;
        }
        
        public int getSkyLight() {
            return this.skyLight;
        }
        
        @Override
        public int hashCode() {
            int hash = 7;
            hash = 47 * hash + this.blockLight;
            hash = 47 * hash + this.skyLight;
            return hash;
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if (this.getClass() != obj.getClass()) {
                return false;
            }
            final Brightness other = (Brightness)obj;
            return this.blockLight == other.blockLight && this.skyLight == other.skyLight;
        }
        
        @Override
        public String toString() {
            return "Brightness{blockLight=" + this.blockLight + ", skyLight=" + this.skyLight;
        }
    }
}
