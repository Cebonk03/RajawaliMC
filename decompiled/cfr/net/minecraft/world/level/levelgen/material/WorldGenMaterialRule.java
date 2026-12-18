/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.material;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseChunk;
import org.jspecify.annotations.Nullable;

public interface WorldGenMaterialRule {
    public @Nullable BlockState apply(NoiseChunk var1, int var2, int var3, int var4);
}

