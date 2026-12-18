// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.core.Direction;

public interface BlockAndTintGetter extends BlockGetter
{
    float getShade(final Direction p0, final boolean p1);
    
    LevelLightEngine getLightEngine();
    
    int getBlockTint(final BlockPos p0, final ColorResolver p1);
    
    default int getBrightness(final LightLayer lightLayer, final BlockPos pos) {
        return this.getLightEngine().getLayerListener(lightLayer).getLightValue(pos);
    }
    
    default int getRawBrightness(final BlockPos pos, final int amount) {
        return this.getLightEngine().getRawBrightness(pos, amount);
    }
    
    default boolean canSeeSky(final BlockPos pos) {
        return this.getBrightness(LightLayer.SKY, pos) >= 15;
    }
}
