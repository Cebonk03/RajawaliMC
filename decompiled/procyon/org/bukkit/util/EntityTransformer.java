// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util;

import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.generator.LimitedRegion;
import org.jetbrains.annotations.ApiStatus;

@FunctionalInterface
@ApiStatus.Experimental
public interface EntityTransformer
{
    boolean transform(@NotNull final LimitedRegion p0, final int p1, final int p2, final int p3, @NotNull final Entity p4, final boolean p5);
}
