// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.minecraft.world.level.chunk.DataLayer;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.LightLayer;

public abstract class LayerLightSectionStorage<M extends DataLayerStorageMap<M>>
{
    private final LightLayer layer;
    protected final LightChunkGetter chunkSource;
    protected final Long2ByteMap sectionStates;
    private final LongSet columnsWithSources;
    protected volatile M visibleSectionData;
    protected final M updatingSectionData;
    protected final LongSet changedSections;
    protected final LongSet sectionsAffectedByLightUpdates;
    protected final Long2ObjectMap<DataLayer> queuedSections;
    private final LongSet columnsToRetainQueuedDataFor;
    private final LongSet toRemove;
    protected volatile boolean hasInconsistencies;
    
    protected LayerLightSectionStorage(final LightLayer layer, final LightChunkGetter chunkSource, final M updatingSectionData) {
        this.sectionStates = new Long2ByteOpenHashMap();
        this.columnsWithSources = new LongOpenHashSet();
        this.changedSections = new LongOpenHashSet();
        this.sectionsAffectedByLightUpdates = new LongOpenHashSet();
        this.queuedSections = Long2ObjectMaps.synchronize(new Long2ObjectOpenHashMap<DataLayer>());
        this.columnsToRetainQueuedDataFor = new LongOpenHashSet();
        this.toRemove = new LongOpenHashSet();
        this.layer = layer;
        this.chunkSource = chunkSource;
        this.updatingSectionData = updatingSectionData;
        (this.visibleSectionData = updatingSectionData.copy()).disableCache();
        this.sectionStates.defaultReturnValue((byte)0);
    }
    
    protected boolean storingLightForSection(final long sectionPos) {
        return this.getDataLayer(sectionPos, true) != null;
    }
    
    protected DataLayer getDataLayer(final long sectionPos, final boolean cached) {
        return this.getDataLayer(cached ? this.updatingSectionData : this.visibleSectionData, sectionPos);
    }
    
    protected DataLayer getDataLayer(final M map, final long sectionPos) {
        return map.getLayer(sectionPos);
    }
    
    protected DataLayer getDataLayerToWrite(final long sectionPos) {
        DataLayer layer = this.updatingSectionData.getLayer(sectionPos);
        if (layer == null) {
            return null;
        }
        if (this.changedSections.add(sectionPos)) {
            layer = layer.copy();
            this.updatingSectionData.setLayer(sectionPos, layer);
            this.updatingSectionData.clearCache();
        }
        return layer;
    }
    
    public DataLayer getDataLayerData(final long sectionPos) {
        final DataLayer dataLayer = this.queuedSections.get(sectionPos);
        return (dataLayer != null) ? dataLayer : this.getDataLayer(sectionPos, false);
    }
    
    protected abstract int getLightValue(final long p0);
    
    protected int getStoredLevel(final long pos) {
        final long packedSectionPos = SectionPos.blockToSection(pos);
        final DataLayer dataLayer = this.getDataLayer(packedSectionPos, true);
        return dataLayer.get(SectionPos.sectionRelative(BlockPos.getX(pos)), SectionPos.sectionRelative(BlockPos.getY(pos)), SectionPos.sectionRelative(BlockPos.getZ(pos)));
    }
    
    protected void setStoredLevel(final long pos, final int lightLevel) {
        final long packedSectionPos = SectionPos.blockToSection(pos);
        DataLayer dataLayer;
        if (this.changedSections.add(packedSectionPos)) {
            dataLayer = this.updatingSectionData.copyDataLayer(packedSectionPos);
        }
        else {
            dataLayer = this.getDataLayer(packedSectionPos, true);
        }
        dataLayer.set(SectionPos.sectionRelative(BlockPos.getX(pos)), SectionPos.sectionRelative(BlockPos.getY(pos)), SectionPos.sectionRelative(BlockPos.getZ(pos)), lightLevel);
        final LongSet sectionsAffectedByLightUpdates = this.sectionsAffectedByLightUpdates;
        Objects.requireNonNull(sectionsAffectedByLightUpdates);
        SectionPos.aroundAndAtBlockPos(pos, sectionsAffectedByLightUpdates::add);
    }
    
    protected void markSectionAndNeighborsAsAffected(final long sectionPos) {
        final int sectionX = SectionPos.x(sectionPos);
        final int sectionY = SectionPos.y(sectionPos);
        final int sectionZ = SectionPos.z(sectionPos);
        for (int i = -1; i <= 1; ++i) {
            for (int i2 = -1; i2 <= 1; ++i2) {
                for (int i3 = -1; i3 <= 1; ++i3) {
                    this.sectionsAffectedByLightUpdates.add(SectionPos.asLong(sectionX + i2, sectionY + i3, sectionZ + i));
                }
            }
        }
    }
    
    protected DataLayer createDataLayer(final long sectionPos) {
        final DataLayer dataLayer = this.queuedSections.get(sectionPos);
        return (dataLayer != null) ? dataLayer : new DataLayer();
    }
    
    protected boolean hasInconsistencies() {
        return this.hasInconsistencies;
    }
    
    protected void markNewInconsistencies(final LightEngine<M, ?> lightEngine) {
        if (this.hasInconsistencies) {
            this.hasInconsistencies = false;
            for (final long l : this.toRemove) {
                final DataLayer dataLayer = this.queuedSections.remove(l);
                final DataLayer dataLayer2 = this.updatingSectionData.removeLayer(l);
                if (this.columnsToRetainQueuedDataFor.contains(SectionPos.getZeroNode(l))) {
                    if (dataLayer != null) {
                        this.queuedSections.put(l, dataLayer);
                    }
                    else {
                        if (dataLayer2 == null) {
                            continue;
                        }
                        this.queuedSections.put(l, dataLayer2);
                    }
                }
            }
            this.updatingSectionData.clearCache();
            for (final long lx : this.toRemove) {
                this.onNodeRemoved(lx);
                this.changedSections.add(lx);
            }
            this.toRemove.clear();
            final ObjectIterator<Long2ObjectMap.Entry<DataLayer>> objectIterator = Long2ObjectMaps.fastIterator(this.queuedSections);
            while (objectIterator.hasNext()) {
                final Long2ObjectMap.Entry<DataLayer> entry = objectIterator.next();
                final long longKey = entry.getLongKey();
                if (this.storingLightForSection(longKey)) {
                    final DataLayer dataLayer2 = entry.getValue();
                    if (this.updatingSectionData.getLayer(longKey) != dataLayer2) {
                        this.updatingSectionData.setLayer(longKey, dataLayer2);
                        this.changedSections.add(longKey);
                    }
                    objectIterator.remove();
                }
            }
            this.updatingSectionData.clearCache();
        }
    }
    
    protected void onNodeAdded(final long sectionPos) {
    }
    
    protected void onNodeRemoved(final long sectionPos) {
    }
    
    protected void setLightEnabled(final long sectionPos, final boolean lightEnabled) {
        if (lightEnabled) {
            this.columnsWithSources.add(sectionPos);
        }
        else {
            this.columnsWithSources.remove(sectionPos);
        }
    }
    
    protected boolean lightOnInSection(final long sectionPos) {
        final long zeroNode = SectionPos.getZeroNode(sectionPos);
        return this.columnsWithSources.contains(zeroNode);
    }
    
    protected boolean lightOnInColumn(final long columnPos) {
        return this.columnsWithSources.contains(columnPos);
    }
    
    public void retainData(final long sectionColumnPos, final boolean retain) {
        if (retain) {
            this.columnsToRetainQueuedDataFor.add(sectionColumnPos);
        }
        else {
            this.columnsToRetainQueuedDataFor.remove(sectionColumnPos);
        }
    }
    
    protected void queueSectionData(final long sectionPos, final DataLayer data) {
        if (data != null) {
            this.queuedSections.put(sectionPos, data);
            this.hasInconsistencies = true;
        }
        else {
            this.queuedSections.remove(sectionPos);
        }
    }
    
    protected void updateSectionStatus(final long sectionPos, final boolean isEmpty) {
        final byte b = this.sectionStates.get(sectionPos);
        final byte b2 = SectionState.hasData(b, !isEmpty);
        if (b != b2) {
            this.putSectionState(sectionPos, b2);
            final int i = isEmpty ? -1 : 1;
            for (int i2 = -1; i2 <= 1; ++i2) {
                for (int i3 = -1; i3 <= 1; ++i3) {
                    for (int i4 = -1; i4 <= 1; ++i4) {
                        if (i2 != 0 || i3 != 0 || i4 != 0) {
                            final long l = SectionPos.offset(sectionPos, i2, i3, i4);
                            final byte b3 = this.sectionStates.get(l);
                            this.putSectionState(l, SectionState.neighborCount(b3, SectionState.neighborCount(b3) + i));
                        }
                    }
                }
            }
        }
    }
    
    protected void putSectionState(final long sectionPos, final byte sectionState) {
        if (sectionState != 0) {
            if (this.sectionStates.put(sectionPos, sectionState) == 0) {
                this.initializeSection(sectionPos);
            }
        }
        else if (this.sectionStates.remove(sectionPos) != 0) {
            this.removeSection(sectionPos);
        }
    }
    
    private void initializeSection(final long sectionPos) {
        if (!this.toRemove.remove(sectionPos)) {
            this.updatingSectionData.setLayer(sectionPos, this.createDataLayer(sectionPos));
            this.changedSections.add(sectionPos);
            this.onNodeAdded(sectionPos);
            this.markSectionAndNeighborsAsAffected(sectionPos);
            this.hasInconsistencies = true;
        }
    }
    
    private void removeSection(final long sectionPos) {
        this.toRemove.add(sectionPos);
        this.hasInconsistencies = true;
    }
    
    protected void swapSectionMap() {
        if (!this.changedSections.isEmpty()) {
            final M dataLayerStorageMap = this.updatingSectionData.copy();
            dataLayerStorageMap.disableCache();
            this.visibleSectionData = dataLayerStorageMap;
            this.changedSections.clear();
        }
        if (!this.sectionsAffectedByLightUpdates.isEmpty()) {
            final LongIterator longIterator = this.sectionsAffectedByLightUpdates.iterator();
            while (longIterator.hasNext()) {
                final long l = longIterator.nextLong();
                this.chunkSource.onLightUpdate(this.layer, SectionPos.of(l));
            }
            this.sectionsAffectedByLightUpdates.clear();
        }
    }
    
    public SectionType getDebugSectionType(final long sectionPos) {
        return SectionState.type(this.sectionStates.get(sectionPos));
    }
    
    protected static class SectionState
    {
        public static final byte EMPTY = 0;
        private static final int MIN_NEIGHBORS = 0;
        private static final int MAX_NEIGHBORS = 26;
        private static final byte HAS_DATA_BIT = 32;
        private static final byte NEIGHBOR_COUNT_BITS = 31;
        
        public static byte hasData(final byte sectionState, final boolean hasData) {
            return (byte)(hasData ? (sectionState | 0x20) : (sectionState & 0xFFFFFFDF));
        }
        
        public static byte neighborCount(final byte sectionState, final int neighborCount) {
            if (neighborCount >= 0 && neighborCount <= 26) {
                return (byte)((sectionState & 0xFFFFFFE0) | (neighborCount & 0x1F));
            }
            throw new IllegalArgumentException("Neighbor count was not within range [0; 26]");
        }
        
        public static boolean hasData(final byte sectionState) {
            return (sectionState & 0x20) != 0x0;
        }
        
        public static int neighborCount(final byte sectionState) {
            return sectionState & 0x1F;
        }
        
        public static SectionType type(final byte sectionState) {
            if (sectionState == 0) {
                return SectionType.EMPTY;
            }
            return hasData(sectionState) ? SectionType.LIGHT_AND_DATA : SectionType.LIGHT_ONLY;
        }
    }
    
    public enum SectionType
    {
        EMPTY("2"), 
        LIGHT_ONLY("1"), 
        LIGHT_AND_DATA("0");
        
        private final String display;
        
        private SectionType(final String display) {
            this.display = display;
        }
        
        public String display() {
            return this.display;
        }
    }
}
