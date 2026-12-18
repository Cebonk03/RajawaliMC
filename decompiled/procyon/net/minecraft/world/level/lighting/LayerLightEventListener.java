// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.core.SectionPos;

public interface LayerLightEventListener extends LightEventListener
{
    DataLayer getDataLayerData(final SectionPos p0);
    
    int getLightValue(final BlockPos p0);
    
    public enum DummyLightLayerEventListener implements LayerLightEventListener
    {
        INSTANCE;
        
        @Override
        public DataLayer getDataLayerData(final SectionPos sectionPos) {
            return null;
        }
        
        @Override
        public int getLightValue(final BlockPos pos) {
            return 0;
        }
        
        @Override
        public void checkBlock(final BlockPos pos) {
        }
        
        @Override
        public boolean hasLightWork() {
            return false;
        }
        
        @Override
        public int runLightUpdates() {
            return 0;
        }
        
        @Override
        public void updateSectionStatus(final SectionPos pos, final boolean isEmpty) {
        }
        
        @Override
        public void setLightEnabled(final ChunkPos chunkPos, final boolean lightEnabled) {
        }
        
        @Override
        public void propagateLightSources(final ChunkPos chunkPos) {
        }
    }
}
