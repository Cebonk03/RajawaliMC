// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import com.mojang.logging.LogUtils;
import java.util.stream.Stream;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.core.SectionPos;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import org.slf4j.Logger;

public class TransientEntitySectionManager<T extends EntityAccess>
{
    static final Logger LOGGER;
    final LevelCallback<T> callbacks;
    final EntityLookup<T> entityStorage;
    final EntitySectionStorage<T> sectionStorage;
    private final LongSet tickingChunks;
    private final LevelEntityGetter<T> entityGetter;
    
    public TransientEntitySectionManager(final Class<T> clazz, final LevelCallback<T> callbacks) {
        this.tickingChunks = new LongOpenHashSet();
        this.entityStorage = new EntityLookup<T>();
        this.sectionStorage = new EntitySectionStorage<T>(clazz, packedChunkPos -> this.tickingChunks.contains(packedChunkPos) ? Visibility.TICKING : Visibility.TRACKED);
        this.callbacks = callbacks;
        this.entityGetter = new LevelEntityGetterAdapter<T>(this.entityStorage, this.sectionStorage);
    }
    
    public void startTicking(final ChunkPos pos) {
        final long packedChunkPos = pos.toLong();
        this.tickingChunks.add(packedChunkPos);
        this.sectionStorage.getExistingSectionsInChunk(packedChunkPos).forEach(section -> {
            final Visibility visibility = section.updateChunkStatus(Visibility.TICKING);
            if (!visibility.isTicking()) {
                section.getEntities().filter(entity -> !entity.isAlwaysTicking());
                final LevelCallback<T> callbacks = this.callbacks;
                Objects.requireNonNull(callbacks);
                final Object o;
                ((Stream)o).forEach(callbacks::onTickingStart);
            }
        });
    }
    
    public void stopTicking(final ChunkPos pos) {
        final long packedChunkPos = pos.toLong();
        this.tickingChunks.remove(packedChunkPos);
        this.sectionStorage.getExistingSectionsInChunk(packedChunkPos).forEach(section -> {
            final Visibility visibility = section.updateChunkStatus(Visibility.TRACKED);
            if (visibility.isTicking()) {
                section.getEntities().filter(entity -> !entity.isAlwaysTicking());
                final LevelCallback<T> callbacks = this.callbacks;
                Objects.requireNonNull(callbacks);
                final Object o;
                ((Stream)o).forEach(callbacks::onTickingEnd);
            }
        });
    }
    
    public LevelEntityGetter<T> getEntityGetter() {
        return this.entityGetter;
    }
    
    public void addEntity(final T entity) {
        this.entityStorage.add(entity);
        final long packedSectionPos = SectionPos.asLong(entity.blockPosition());
        final EntitySection<T> section = this.sectionStorage.getOrCreateSection(packedSectionPos);
        section.add(entity);
        entity.setLevelCallback(new Callback(entity, packedSectionPos, section));
        this.callbacks.onCreated(entity);
        this.callbacks.onTrackingStart(entity);
        if (entity.isAlwaysTicking() || section.getStatus().isTicking()) {
            this.callbacks.onTickingStart(entity);
        }
    }
    
    @VisibleForDebug
    public int count() {
        return this.entityStorage.count();
    }
    
    void removeSectionIfEmpty(final long section, final EntitySection<T> entitySection) {
        if (entitySection.isEmpty()) {
            this.sectionStorage.remove(section);
        }
    }
    
    @VisibleForDebug
    public String gatherStats() {
        return this.entityStorage.count() + "," + this.sectionStorage.count() + "," + this.tickingChunks.size();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    class Callback implements EntityInLevelCallback
    {
        private final T entity;
        private long currentSectionKey;
        private EntitySection<T> currentSection;
        
        Callback(final T entity, final long currentSectionKey, final EntitySection<T> currentSection) {
            this.entity = entity;
            this.currentSectionKey = currentSectionKey;
            this.currentSection = currentSection;
        }
        
        @Override
        public void onMove() {
            final BlockPos blockPos = this.entity.blockPosition();
            final long packedSectionPos = SectionPos.asLong(blockPos);
            if (packedSectionPos != this.currentSectionKey) {
                final Visibility status = this.currentSection.getStatus();
                if (!this.currentSection.remove(this.entity)) {
                    TransientEntitySectionManager.LOGGER.warn("Entity {} wasn't found in section {} (moving to {})", this.entity, SectionPos.of(this.currentSectionKey), packedSectionPos);
                }
                TransientEntitySectionManager.this.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
                final EntitySection<T> section = TransientEntitySectionManager.this.sectionStorage.getOrCreateSection(packedSectionPos);
                section.add(this.entity);
                this.currentSection = section;
                this.currentSectionKey = packedSectionPos;
                TransientEntitySectionManager.this.callbacks.onSectionChange(this.entity);
                if (!this.entity.isAlwaysTicking()) {
                    final boolean isTicking = status.isTicking();
                    final boolean isTicking2 = section.getStatus().isTicking();
                    if (isTicking && !isTicking2) {
                        TransientEntitySectionManager.this.callbacks.onTickingEnd(this.entity);
                    }
                    else if (!isTicking && isTicking2) {
                        TransientEntitySectionManager.this.callbacks.onTickingStart(this.entity);
                    }
                }
            }
        }
        
        @Override
        public void onRemove(final Entity.RemovalReason reason) {
            if (!this.currentSection.remove(this.entity)) {
                TransientEntitySectionManager.LOGGER.warn("Entity {} wasn't found in section {} (destroying due to {})", this.entity, SectionPos.of(this.currentSectionKey), reason);
            }
            final Visibility status = this.currentSection.getStatus();
            if (status.isTicking() || this.entity.isAlwaysTicking()) {
                TransientEntitySectionManager.this.callbacks.onTickingEnd(this.entity);
            }
            TransientEntitySectionManager.this.callbacks.onTrackingEnd(this.entity);
            TransientEntitySectionManager.this.callbacks.onDestroyed(this.entity);
            TransientEntitySectionManager.this.entityStorage.remove(this.entity);
            this.entity.setLevelCallback(Callback.NULL);
            TransientEntitySectionManager.this.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
        }
    }
}
