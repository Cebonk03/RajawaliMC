// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import java.util.function.Consumer;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.AbortableIterationConsumer;
import java.util.UUID;

public class LevelEntityGetterAdapter<T extends EntityAccess> implements LevelEntityGetter<T>
{
    private final EntityLookup<T> visibleEntities;
    public final EntitySectionStorage<T> sectionStorage;
    
    public LevelEntityGetterAdapter(final EntityLookup<T> visibleEntities, final EntitySectionStorage<T> sectionStorage) {
        this.visibleEntities = visibleEntities;
        this.sectionStorage = sectionStorage;
    }
    
    @Override
    public T get(final int id) {
        return this.visibleEntities.getEntity(id);
    }
    
    @Override
    public T get(final UUID uuid) {
        return this.visibleEntities.getEntity(uuid);
    }
    
    @Override
    public Iterable<T> getAll() {
        return this.visibleEntities.getAllEntities();
    }
    
    @Override
    public <U extends T> void get(final EntityTypeTest<T, U> test, final AbortableIterationConsumer<U> consumer) {
        this.visibleEntities.getEntities(test, consumer);
    }
    
    @Override
    public void get(final AABB boundingBox, final Consumer<T> consumer) {
        this.sectionStorage.getEntities(boundingBox, AbortableIterationConsumer.forConsumer(consumer));
    }
    
    @Override
    public <U extends T> void get(final EntityTypeTest<T, U> test, final AABB bounds, final AbortableIterationConsumer<U> consumer) {
        this.sectionStorage.getEntities(test, bounds, consumer);
    }
}
