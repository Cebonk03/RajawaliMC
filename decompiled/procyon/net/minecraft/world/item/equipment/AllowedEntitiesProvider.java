// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.equipment;

import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.HolderGetter;

@FunctionalInterface
public interface AllowedEntitiesProvider
{
    HolderSet<EntityType<?>> get(final HolderGetter<EntityType<?>> p0);
}
