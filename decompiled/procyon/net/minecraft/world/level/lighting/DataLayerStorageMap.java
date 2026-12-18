// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.world.level.chunk.DataLayer;

public abstract class DataLayerStorageMap<M extends DataLayerStorageMap<M>>
{
    private static final int CACHE_SIZE = 2;
    private final long[] lastSectionKeys;
    private final DataLayer[] lastSections;
    private boolean cacheEnabled;
    protected final Long2ObjectOpenHashMap<DataLayer> map;
    
    protected DataLayerStorageMap(final Long2ObjectOpenHashMap<DataLayer> map) {
        this.lastSectionKeys = new long[2];
        this.lastSections = new DataLayer[2];
        this.map = map;
        this.clearCache();
        this.cacheEnabled = true;
    }
    
    public abstract M copy();
    
    public DataLayer copyDataLayer(final long index) {
        final DataLayer dataLayer = this.map.get(index).copy();
        this.map.put(index, dataLayer);
        this.clearCache();
        return dataLayer;
    }
    
    public boolean hasLayer(final long sectionPos) {
        return this.map.containsKey(sectionPos);
    }
    
    public DataLayer getLayer(final long sectionPos) {
        if (this.cacheEnabled) {
            for (int i = 0; i < 2; ++i) {
                if (sectionPos == this.lastSectionKeys[i]) {
                    return this.lastSections[i];
                }
            }
        }
        final DataLayer dataLayer = this.map.get(sectionPos);
        if (dataLayer == null) {
            return null;
        }
        if (this.cacheEnabled) {
            for (int i2 = 1; i2 > 0; --i2) {
                this.lastSectionKeys[i2] = this.lastSectionKeys[i2 - 1];
                this.lastSections[i2] = this.lastSections[i2 - 1];
            }
            this.lastSectionKeys[0] = sectionPos;
            this.lastSections[0] = dataLayer;
        }
        return dataLayer;
    }
    
    public DataLayer removeLayer(final long sectionPos) {
        return this.map.remove(sectionPos);
    }
    
    public void setLayer(final long sectionPos, final DataLayer array) {
        this.map.put(sectionPos, array);
    }
    
    public void clearCache() {
        for (int i = 0; i < 2; ++i) {
            this.lastSectionKeys[i] = Long.MAX_VALUE;
            this.lastSections[i] = null;
        }
    }
    
    public void disableCache() {
        this.cacheEnabled = false;
    }
}
