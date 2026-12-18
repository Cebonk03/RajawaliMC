/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk;

import com.google.common.base.Supplier;
import java.util.function.Function;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;

final class ChunkGenerator$$Lambda
implements Supplier {
    private final BiomeSource arg$1;
    private final Function arg$2;
    private static transient /* synthetic */ String QmEiKnJNcj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChunkGenerator$$Lambda(BiomeSource biomeSource, Function function) {
        this.arg$1 = biomeSource;
        this.arg$2 = function;
    }

    @Override
    public Object get() {
        return ChunkGenerator.lambda$new$2(this.arg$1, this.arg$2);
    }
}

