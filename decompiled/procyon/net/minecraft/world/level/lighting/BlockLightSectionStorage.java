// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.DataLayer;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public class BlockLightSectionStorage extends LayerLightSectionStorage<BlockDataLayerStorageMap>
{
    protected BlockLightSectionStorage(final LightChunkGetter chunkSource) {
        super(LightLayer.BLOCK, chunkSource, new BlockDataLayerStorageMap(new Long2ObjectOpenHashMap<DataLayer>()));
    }
    
    @Override
    protected int getLightValue(final long pos) {
        final long packedSectionPos = SectionPos.blockToSection(pos);
        final DataLayer dataLayer = this.getDataLayer(packedSectionPos, false);
        return (dataLayer == null) ? 0 : dataLayer.get(SectionPos.sectionRelative(BlockPos.getX(pos)), SectionPos.sectionRelative(BlockPos.getY(pos)), SectionPos.sectionRelative(BlockPos.getZ(pos)));
    }
    
    protected static final class BlockDataLayerStorageMap extends DataLayerStorageMap<BlockDataLayerStorageMap>
    {
        public BlockDataLayerStorageMap(final Long2ObjectOpenHashMap<DataLayer> map) {
            super(map);
        }
        
        @Override
        public BlockDataLayerStorageMap copy() {
            return new BlockDataLayerStorageMap(super.map.clone());
        }
    }
}
