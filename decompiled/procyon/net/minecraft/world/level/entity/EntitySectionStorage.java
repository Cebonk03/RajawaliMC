// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import net.minecraft.util.VisibleForDebug;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.function.Predicate;
import java.util.function.LongFunction;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.PrimitiveIterator;
import java.util.stream.StreamSupport;
import java.util.Spliterators;
import net.minecraft.world.level.ChunkPos;
import java.util.stream.LongStream;
import it.unimi.dsi.fastutil.longs.LongIterator;
import net.minecraft.core.SectionPos;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.phys.AABB;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.List;
import java.util.ArrayList;
import it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;

public class EntitySectionStorage<T extends EntityAccess>
{
    public static final int CHONKY_ENTITY_SEARCH_GRACE = 2;
    public static final int MAX_NON_CHONKY_ENTITY_SIZE = 4;
    private final Class<T> entityClass;
    private final Long2ObjectFunction<Visibility> intialSectionVisibility;
    private final Long2ObjectMap<EntitySection<T>> sections;
    private final LongSortedSet sectionIds;
    
    public EntitySectionStorage(final Class<T> entityClass, final Long2ObjectFunction<Visibility> initialSectionVisibility) {
        this.sections = new Long2ObjectOpenHashMap<EntitySection<T>>();
        this.sectionIds = (LongSortedSet)new LongAVLTreeSet();
        this.entityClass = entityClass;
        this.intialSectionVisibility = initialSectionVisibility;
    }
    
    public Iterable<T> getAllEntities() {
        final List<T> ret = new ArrayList<T>();
        for (final EntitySection<T> section : this.sections.values()) {
            section.getEntities(ret);
        }
        return ret;
    }
    
    public void forEachAccessibleNonEmptySection(final AABB boundingBox, final AbortableIterationConsumer<EntitySection<T>> consumer) {
        final int sectionPosCoord = SectionPos.posToSectionCoord(boundingBox.minX - 2.0);
        final int sectionPosCoord2 = SectionPos.posToSectionCoord(boundingBox.minY - 4.0);
        final int sectionPosCoord3 = SectionPos.posToSectionCoord(boundingBox.minZ - 2.0);
        final int sectionPosCoord4 = SectionPos.posToSectionCoord(boundingBox.maxX + 2.0);
        final int sectionPosCoord5 = SectionPos.posToSectionCoord(boundingBox.maxY + 0.0);
        final int sectionPosCoord6 = SectionPos.posToSectionCoord(boundingBox.maxZ + 2.0);
        for (int i = sectionPosCoord; i <= sectionPosCoord4; ++i) {
            final long packedSectionPos = SectionPos.asLong(i, 0, 0);
            final long packedSectionPos2 = SectionPos.asLong(i, -1, -1);
            final LongIterator longIterator = this.sectionIds.subSet(packedSectionPos, packedSectionPos2 + 1L).iterator();
            while (longIterator.hasNext()) {
                final long l = longIterator.nextLong();
                final int sectionY = SectionPos.y(l);
                final int sectionZ = SectionPos.z(l);
                if (sectionY >= sectionPosCoord2 && sectionY <= sectionPosCoord5 && sectionZ >= sectionPosCoord3 && sectionZ <= sectionPosCoord6) {
                    final EntitySection<T> entitySection = this.sections.get(l);
                    if (entitySection != null && !entitySection.isEmpty() && entitySection.getStatus().isAccessible() && consumer.accept(entitySection).shouldAbort()) {
                        return;
                    }
                    continue;
                }
            }
        }
    }
    
    public LongStream getExistingSectionPositionsInChunk(final long pos) {
        final int x = ChunkPos.getX(pos);
        final int z = ChunkPos.getZ(pos);
        final LongSortedSet chunkSections = this.getChunkSections(x, z);
        if (chunkSections.isEmpty()) {
            return LongStream.empty();
        }
        final PrimitiveIterator.OfLong ofLong = chunkSections.iterator();
        return StreamSupport.longStream(Spliterators.spliteratorUnknownSize(ofLong, 1301), false);
    }
    
    private LongSortedSet getChunkSections(final int x, final int z) {
        final long packedSectionPos = SectionPos.asLong(x, 0, z);
        final long packedSectionPos2 = SectionPos.asLong(x, -1, z);
        return this.sectionIds.subSet(packedSectionPos, packedSectionPos2 + 1L);
    }
    
    public Stream<EntitySection<T>> getExistingSectionsInChunk(final long pos) {
        final LongStream existingSectionPositionsInChunk = this.getExistingSectionPositionsInChunk(pos);
        final Long2ObjectMap<EntitySection<T>> sections = this.sections;
        Objects.requireNonNull(sections);
        return existingSectionPositionsInChunk.mapToObj((LongFunction<?>)sections::get).filter((Predicate<? super EntitySection<T>>)Objects::nonNull);
    }
    
    private static long getChunkKeyFromSectionKey(final long pos) {
        return ChunkPos.asLong(SectionPos.x(pos), SectionPos.z(pos));
    }
    
    public EntitySection<T> getOrCreateSection(final long sectionPos) {
        return this.sections.computeIfAbsent(sectionPos, this::createSection);
    }
    
    public EntitySection<T> getSection(final long sectionPos) {
        return this.sections.get(sectionPos);
    }
    
    private EntitySection<T> createSection(final long sectionPos) {
        final long chunkKeyFromSectionKey = getChunkKeyFromSectionKey(sectionPos);
        final Visibility visibility = this.intialSectionVisibility.get(chunkKeyFromSectionKey);
        this.sectionIds.add(sectionPos);
        return new EntitySection<T>(this.entityClass, visibility);
    }
    
    public LongSet getAllChunksWithExistingSections() {
        final LongSet set = new LongOpenHashSet();
        this.sections.keySet().forEach(sectionId -> set.add(getChunkKeyFromSectionKey(sectionId)));
        return set;
    }
    
    public void getEntities(final AABB bounds, final AbortableIterationConsumer<T> consumer) {
        this.forEachAccessibleNonEmptySection(bounds, section -> section.getEntities(bounds, consumer));
    }
    
    public <U extends T> void getEntities(final EntityTypeTest<T, U> test, final AABB bounds, final AbortableIterationConsumer<U> consumer) {
        this.forEachAccessibleNonEmptySection(bounds, section -> section.getEntities(test, bounds, consumer));
    }
    
    public void remove(final long sectionId) {
        this.sections.remove(sectionId);
        this.sectionIds.remove(sectionId);
    }
    
    @VisibleForDebug
    public int count() {
        return this.sectionIds.size();
    }
}
