/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.util;

import org.bukkit.entity.Entity;
import org.bukkit.generator.LimitedRegion;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
@ApiStatus.Experimental
public interface EntityTransformer {
    public boolean transform(@NotNull LimitedRegion var1, int var2, int var3, int var4, @NotNull Entity var5, boolean var6);
}

