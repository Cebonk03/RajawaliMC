// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;

public interface LightChunkGetter
{
    LightChunk getChunkForLighting(final int p0, final int p1);
    
    default void onLightUpdate(final LightLayer lightLayer, final SectionPos pos) {
    }
    
    BlockGetter getLevel();
}
