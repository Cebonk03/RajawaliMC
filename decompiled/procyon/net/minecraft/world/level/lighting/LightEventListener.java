// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos;

public interface LightEventListener
{
    void checkBlock(final BlockPos p0);
    
    boolean hasLightWork();
    
    int runLightUpdates();
    
    default void updateSectionStatus(final BlockPos pos, final boolean isQueueEmpty) {
        this.updateSectionStatus(SectionPos.of(pos), isQueueEmpty);
    }
    
    void updateSectionStatus(final SectionPos p0, final boolean p1);
    
    void setLightEnabled(final ChunkPos p0, final boolean p1);
    
    void propagateLightSources(final ChunkPos p0);
}
