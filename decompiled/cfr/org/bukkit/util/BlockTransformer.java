/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.util;

import org.bukkit.block.BlockState;
import org.bukkit.generator.LimitedRegion;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
@ApiStatus.Experimental
public interface BlockTransformer {
    @NotNull
    public BlockState transform(@NotNull LimitedRegion var1, int var2, int var3, int var4, @NotNull BlockState var5, @NotNull TransformationState var6);

    public static interface TransformationState {
        @NotNull
        public BlockState getOriginal();

        @NotNull
        public BlockState getWorld();
    }
}

