// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.waypoints;

import net.minecraft.world.entity.Entity;

@FunctionalInterface
public interface PartialTickSupplier
{
    float apply(final Entity p0);
}
