/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.level;

import java.util.function.Predicate;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;

final class ChunkMap$$Lambda
implements Predicate {
    private final int arg$1;
    private static transient /* synthetic */ String FilJuHvLLL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChunkMap$$Lambda(int n) {
        this.arg$1 = n;
    }

    public boolean test(Object object) {
        return ChunkMap.lambda$allChunksWithAtLeastStatus$2(this.arg$1, (ChunkHolder)object);
    }
}

