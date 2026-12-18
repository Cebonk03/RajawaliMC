// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.world.level.chunk.DataLayer;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public class SkyLightSectionStorage extends LayerLightSectionStorage<SkyDataLayerStorageMap>
{
    protected SkyLightSectionStorage(final LightChunkGetter chunkSource) {
        super(LightLayer.SKY, chunkSource, new SkyDataLayerStorageMap(new Long2ObjectOpenHashMap<DataLayer>(), new Long2IntOpenHashMap(), Integer.MAX_VALUE));
    }
    
    @Override
    protected int getLightValue(final long pos) {
        return this.getLightValue(pos, false);
    }
    
    protected int getLightValue(long packedPos, final boolean updateAll) {
        long packedSectionPos = SectionPos.blockToSection(packedPos);
        int sectionY = SectionPos.y(packedSectionPos);
        final SkyDataLayerStorageMap skyDataLayerStorageMap = (SkyDataLayerStorageMap)(updateAll ? super.updatingSectionData : ((SkyDataLayerStorageMap)super.visibleSectionData));
        final int i = skyDataLayerStorageMap.topSections.get(SectionPos.getZeroNode(packedSectionPos));
        if (i != skyDataLayerStorageMap.currentLowestY && sectionY < i) {
            DataLayer dataLayer = this.getDataLayer(skyDataLayerStorageMap, packedSectionPos);
            if (dataLayer == null) {
                packedPos = BlockPos.getFlatIndex(packedPos);
                while (dataLayer == null) {
                    if (++sectionY >= i) {
                        return 15;
                    }
                    packedSectionPos = SectionPos.offset(packedSectionPos, Direction.UP);
                    dataLayer = this.getDataLayer(skyDataLayerStorageMap, packedSectionPos);
                }
            }
            return dataLayer.get(SectionPos.sectionRelative(BlockPos.getX(packedPos)), SectionPos.sectionRelative(BlockPos.getY(packedPos)), SectionPos.sectionRelative(BlockPos.getZ(packedPos)));
        }
        return (updateAll && !this.lightOnInSection(packedSectionPos)) ? 0 : 15;
    }
    
    @Override
    protected void onNodeAdded(final long sectionPos) {
        final int sectionY = SectionPos.y(sectionPos);
        if (((SkyDataLayerStorageMap)super.updatingSectionData).currentLowestY > sectionY) {
            ((SkyDataLayerStorageMap)super.updatingSectionData).currentLowestY = sectionY;
            ((SkyDataLayerStorageMap)super.updatingSectionData).topSections.defaultReturnValue(((SkyDataLayerStorageMap)super.updatingSectionData).currentLowestY);
        }
        final long zeroNode = SectionPos.getZeroNode(sectionPos);
        final int i = ((SkyDataLayerStorageMap)super.updatingSectionData).topSections.get(zeroNode);
        if (i < sectionY + 1) {
            ((SkyDataLayerStorageMap)super.updatingSectionData).topSections.put(zeroNode, sectionY + 1);
        }
    }
    
    @Override
    protected void onNodeRemoved(final long sectionPos) {
        final long zeroNode = SectionPos.getZeroNode(sectionPos);
        int sectionY = SectionPos.y(sectionPos);
        if (((SkyDataLayerStorageMap)super.updatingSectionData).topSections.get(zeroNode) == sectionY + 1) {
            long l;
            for (l = sectionPos; !this.storingLightForSection(l) && this.hasLightDataAtOrBelow(sectionY); --sectionY, l = SectionPos.offset(l, Direction.DOWN)) {}
            if (this.storingLightForSection(l)) {
                ((SkyDataLayerStorageMap)super.updatingSectionData).topSections.put(zeroNode, sectionY + 1);
            }
            else {
                ((SkyDataLayerStorageMap)super.updatingSectionData).topSections.remove(zeroNode);
            }
        }
    }
    
    @Override
    protected DataLayer createDataLayer(final long sectionPos) {
        final DataLayer dataLayer = super.queuedSections.get(sectionPos);
        if (dataLayer != null) {
            return dataLayer;
        }
        final int i = ((SkyDataLayerStorageMap)super.updatingSectionData).topSections.get(SectionPos.getZeroNode(sectionPos));
        if (i != ((SkyDataLayerStorageMap)super.updatingSectionData).currentLowestY && SectionPos.y(sectionPos) < i) {
            DataLayer dataLayer2;
            for (long l = SectionPos.offset(sectionPos, Direction.UP); (dataLayer2 = this.getDataLayer(l, true)) == null; l = SectionPos.offset(l, Direction.UP)) {}
            return repeatFirstLayer(dataLayer2);
        }
        return this.lightOnInSection(sectionPos) ? new DataLayer(15) : new DataLayer();
    }
    
    private static DataLayer repeatFirstLayer(final DataLayer dataLayer) {
        if (dataLayer.isDefinitelyHomogenous()) {
            return dataLayer.copy();
        }
        final byte[] data = dataLayer.getData();
        final byte[] bytes = new byte[2048];
        for (int i = 0; i < 16; ++i) {
            System.arraycopy(data, 0, bytes, i * 128, 128);
        }
        return new DataLayer(bytes);
    }
    
    protected boolean hasLightDataAtOrBelow(final int y) {
        return y >= ((SkyDataLayerStorageMap)super.updatingSectionData).currentLowestY;
    }
    
    protected boolean isAboveData(final long sectionPos) {
        final long zeroNode = SectionPos.getZeroNode(sectionPos);
        final int i = ((SkyDataLayerStorageMap)super.updatingSectionData).topSections.get(zeroNode);
        return i == ((SkyDataLayerStorageMap)super.updatingSectionData).currentLowestY || SectionPos.y(sectionPos) >= i;
    }
    
    protected int getTopSectionY(final long sectionPos) {
        return ((SkyDataLayerStorageMap)super.updatingSectionData).topSections.get(sectionPos);
    }
    
    protected int getBottomSectionY() {
        return ((SkyDataLayerStorageMap)super.updatingSectionData).currentLowestY;
    }
    
    protected static final class SkyDataLayerStorageMap extends DataLayerStorageMap<SkyDataLayerStorageMap>
    {
        int currentLowestY;
        final Long2IntOpenHashMap topSections;
        
        public SkyDataLayerStorageMap(final Long2ObjectOpenHashMap<DataLayer> map, final Long2IntOpenHashMap topSections, final int currentLowestY) {
            super(map);
            (this.topSections = topSections).defaultReturnValue(currentLowestY);
            this.currentLowestY = currentLowestY;
        }
        
        @Override
        public SkyDataLayerStorageMap copy() {
            return new SkyDataLayerStorageMap(super.map.clone(), this.topSections.clone(), this.currentLowestY);
        }
    }
}
