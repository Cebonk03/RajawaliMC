// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.world;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;

public interface ChunkSystemEntityGetter
{
    List<Entity> moonrise$getHardCollidingEntities(final Entity p0, final AABB p1, final Predicate<? super Entity> p2);
}
