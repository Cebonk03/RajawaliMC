// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.queue;

import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongIterator;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.Iterator;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import java.util.ArrayList;
import java.util.List;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import java.util.concurrent.atomic.AtomicLong;

public final class ChunkUnloadQueue
{
    public final int coordinateShift;
    private final AtomicLong orderGenerator;
    private final ConcurrentLong2ReferenceChainedHashTable<UnloadSection> unloadSections;
    
    public ChunkUnloadQueue(final int coordinateShift) {
        this.orderGenerator = new AtomicLong();
        this.unloadSections = new ConcurrentLong2ReferenceChainedHashTable<UnloadSection>();
        this.coordinateShift = coordinateShift;
    }
    
    public List<SectionToUnload> retrieveForAllRegions() {
        final List<SectionToUnload> ret = new ArrayList<SectionToUnload>();
        final Iterator<ConcurrentLong2ReferenceChainedHashTable.TableEntry<UnloadSection>> iterator = this.unloadSections.entryIterator();
        while (iterator.hasNext()) {
            final ConcurrentLong2ReferenceChainedHashTable.TableEntry<UnloadSection> entry = iterator.next();
            final long key = entry.getKey();
            final UnloadSection section = entry.getValue();
            final int sectionX = CoordinateUtils.getChunkX(key);
            final int sectionZ = CoordinateUtils.getChunkZ(key);
            ret.add(new SectionToUnload(sectionX, sectionZ, section.order, section.chunks.size()));
        }
        ret.sort((s1, s2) -> Long.compare(s1.order, s2.order));
        return ret;
    }
    
    public UnloadSection getSectionUnsynchronized(final int sectionX, final int sectionZ) {
        return this.unloadSections.get(CoordinateUtils.getChunkKey(sectionX, sectionZ));
    }
    
    public UnloadSection removeSection(final int sectionX, final int sectionZ) {
        return this.unloadSections.remove(CoordinateUtils.getChunkKey(sectionX, sectionZ));
    }
    
    public boolean addChunk(final int chunkX, final int chunkZ) {
        final int shift = this.coordinateShift;
        final int sectionX = chunkX >> shift;
        final int sectionZ = chunkZ >> shift;
        final long sectionKey = CoordinateUtils.getChunkKey(sectionX, sectionZ);
        final long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        UnloadSection section = this.unloadSections.get(sectionKey);
        if (section == null) {
            section = new UnloadSection(this.orderGenerator.getAndIncrement());
            this.unloadSections.put(sectionKey, section);
        }
        return section.chunks.add(chunkKey);
    }
    
    public boolean removeChunk(final int chunkX, final int chunkZ) {
        final int shift = this.coordinateShift;
        final int sectionX = chunkX >> shift;
        final int sectionZ = chunkZ >> shift;
        final long sectionKey = CoordinateUtils.getChunkKey(sectionX, sectionZ);
        final long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        final UnloadSection section = this.unloadSections.get(sectionKey);
        if (section == null) {
            return false;
        }
        if (!section.chunks.remove(chunkKey)) {
            return false;
        }
        if (section.chunks.isEmpty()) {
            this.unloadSections.remove(sectionKey);
        }
        return true;
    }
    
    public JsonElement toDebugJson() {
        final JsonArray ret = new JsonArray();
        for (final SectionToUnload section : this.retrieveForAllRegions()) {
            final JsonObject sectionJson = new JsonObject();
            ret.add(sectionJson);
            sectionJson.addProperty("sectionX", section.sectionX());
            sectionJson.addProperty("sectionZ", section.sectionX());
            sectionJson.addProperty("order", section.order());
            final JsonArray coordinates = new JsonArray();
            sectionJson.add("coordinates", coordinates);
            final UnloadSection actualSection = this.getSectionUnsynchronized(section.sectionX(), section.sectionZ());
            if (actualSection != null) {
                final LongIterator iterator = actualSection.chunks.clone().iterator();
                while (iterator.hasNext()) {
                    final long coordinate = iterator.nextLong();
                    final JsonObject coordinateJson = new JsonObject();
                    coordinates.add(coordinateJson);
                    coordinateJson.addProperty("chunkX", CoordinateUtils.getChunkX(coordinate));
                    coordinateJson.addProperty("chunkZ", CoordinateUtils.getChunkZ(coordinate));
                }
            }
        }
        return ret;
    }
    
    record SectionToUnload(int sectionX, int sectionZ, long order, int count) {}
    
    public static final class UnloadSection
    {
        public final long order;
        public final LongLinkedOpenHashSet chunks;
        
        public UnloadSection(final long order) {
            this.chunks = new LongLinkedOpenHashSet();
            this.order = order;
        }
    }
}
