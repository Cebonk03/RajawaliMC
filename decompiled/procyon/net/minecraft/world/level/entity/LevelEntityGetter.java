// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import java.util.function.Consumer;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.AbortableIterationConsumer;
import java.util.UUID;

public interface LevelEntityGetter<T extends EntityAccess>
{
    T get(final int p0);
    
    T get(final UUID p0);
    
    Iterable<T> getAll();
    
     <U extends T> void get(final EntityTypeTest<T, U> p0, final AbortableIterationConsumer<U> p1);
    
    void get(final AABB p0, final Consumer<T> p1);
    
     <U extends T> void get(final EntityTypeTest<T, U> p0, final AABB p1, final AbortableIterationConsumer<U> p2);
}
