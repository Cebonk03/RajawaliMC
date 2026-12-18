/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk;

import com.google.common.base.Stopwatch;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;

final class ChunkGeneratorStructureState$$Lambda
implements Function {
    private final Stopwatch arg$1;
    private final Holder arg$2;
    private static transient /* synthetic */ String vOrjPxXkBZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChunkGeneratorStructureState$$Lambda(Stopwatch stopwatch, Holder holder) {
        this.arg$1 = stopwatch;
        this.arg$2 = holder;
    }

    public Object apply(Object object) {
        return ChunkGeneratorStructureState.lambda$generateRingPositions$6(this.arg$1, this.arg$2, (List)object);
    }
}

