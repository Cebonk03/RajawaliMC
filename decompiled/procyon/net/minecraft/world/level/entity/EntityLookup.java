// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.Entity;
import com.google.common.collect.Iterables;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.util.AbortableIterationConsumer;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import java.util.UUID;
import java.util.Map;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.slf4j.Logger;

public class EntityLookup<T extends EntityAccess>
{
    private static final Logger LOGGER;
    private final Int2ObjectMap<T> byId;
    private final Map<UUID, T> byUuid;
    
    public EntityLookup() {
        this.byId = new Int2ObjectLinkedOpenHashMap<T>();
        this.byUuid = (Map<UUID, T>)Maps.newHashMap();
    }
    
    public <U extends T> void getEntities(final EntityTypeTest<T, U> test, final AbortableIterationConsumer<U> consumer) {
        for (final T entityAccess : this.byId.values()) {
            final U entityAccess2 = test.tryCast(entityAccess);
            if (entityAccess2 != null && consumer.accept(entityAccess2).shouldAbort()) {
                return;
            }
        }
    }
    
    public Iterable<T> getAllEntities() {
        return Iterables.unmodifiableIterable((Iterable<? extends T>)this.byId.values());
    }
    
    public void add(final T entity) {
        final UUID uuid = entity.getUUID();
        if (this.byUuid.containsKey(uuid)) {
            EntityLookup.LOGGER.warn("Duplicate entity UUID {}: {}", uuid, entity);
            if (entity instanceof Entity) {
                final T old = this.byUuid.get(entity.getUUID());
                if (old instanceof final Entity oldCast) {
                    if (oldCast.getId() != entity.getId() && oldCast.valid) {
                        EntityLookup.LOGGER.error("Overwrote an existing entity {} with {}", oldCast, entity);
                    }
                }
            }
        }
        else {
            this.byUuid.put(uuid, entity);
            this.byId.put(entity.getId(), entity);
        }
    }
    
    public void remove(final T entity) {
        this.byUuid.remove(entity.getUUID());
        this.byId.remove(entity.getId());
    }
    
    public T getEntity(final int id) {
        return this.byId.get(id);
    }
    
    public T getEntity(final UUID uuid) {
        return this.byUuid.get(uuid);
    }
    
    public int count() {
        return this.byUuid.size();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
