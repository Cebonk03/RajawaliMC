/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.google.common.base.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;

final class NoiseBasedChunkGenerator$$Lambda
implements Supplier {
    private final Holder arg$1;
    private static transient /* synthetic */ String jokYBaLxLD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NoiseBasedChunkGenerator$$Lambda(Holder holder) {
        this.arg$1 = holder;
    }

    @Override
    public Object get() {
        return NoiseBasedChunkGenerator.lambda$new$3(this.arg$1);
    }
}

