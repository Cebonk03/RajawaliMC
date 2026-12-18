// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import com.mojang.logging.LogUtils;
import net.minecraft.util.VisibleForDebug;
import java.util.stream.Stream;
import java.util.Iterator;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.phys.AABB;
import java.util.Collection;
import java.util.List;
import net.minecraft.util.ClassInstanceMultiMap;
import org.slf4j.Logger;

public class EntitySection<T extends EntityAccess>
{
    private static final Logger LOGGER;
    private final ClassInstanceMultiMap<T> storage;
    private Visibility chunkStatus;
    
    public EntitySection(final Class<T> entityClazz, final Visibility chunkStatus) {
        this.chunkStatus = chunkStatus;
        this.storage = new ClassInstanceMultiMap<T>(entityClazz);
    }
    
    public void getEntities(final List<T> into) {
        into.addAll((Collection<? extends T>)this.storage);
    }
    
    public void add(final T entity) {
        this.storage.add(entity);
    }
    
    public boolean remove(final T entity) {
        return this.storage.remove(entity);
    }
    
    public AbortableIterationConsumer.Continuation getEntities(final AABB bounds, final AbortableIterationConsumer<T> consumer) {
        for (final T entityAccess : this.storage) {
            if (entityAccess.getBoundingBox().intersects(bounds) && consumer.accept(entityAccess).shouldAbort()) {
                return AbortableIterationConsumer.Continuation.ABORT;
            }
        }
        return AbortableIterationConsumer.Continuation.CONTINUE;
    }
    
    public <U extends T> AbortableIterationConsumer.Continuation getEntities(final EntityTypeTest<T, U> test, final AABB bounds, final AbortableIterationConsumer<? super U> consumer) {
        final Collection<? extends T> collection = this.storage.find(test.getBaseClass());
        if (collection.isEmpty()) {
            return AbortableIterationConsumer.Continuation.CONTINUE;
        }
        for (final T entityAccess : collection) {
            final U entityAccess2 = test.tryCast(entityAccess);
            if (entityAccess2 != null && entityAccess.getBoundingBox().intersects(bounds) && consumer.accept(entityAccess2).shouldAbort()) {
                return AbortableIterationConsumer.Continuation.ABORT;
            }
        }
        return AbortableIterationConsumer.Continuation.CONTINUE;
    }
    
    public boolean isEmpty() {
        return this.storage.isEmpty();
    }
    
    public Stream<T> getEntities() {
        return this.storage.stream();
    }
    
    public Visibility getStatus() {
        return this.chunkStatus;
    }
    
    public Visibility updateChunkStatus(final Visibility chunkStatus) {
        final Visibility visibility = this.chunkStatus;
        this.chunkStatus = chunkStatus;
        return visibility;
    }
    
    @VisibleForDebug
    public int size() {
        return this.storage.size();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
