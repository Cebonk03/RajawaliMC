/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.level;

import java.util.function.Predicate;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkLoadCounter;

final class ChunkLoadCounter$$Lambda
implements Predicate {
    private static transient /* synthetic */ String XlIAZHGuOH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChunkLoadCounter$$Lambda() {
    }

    public boolean test(Object object) {
        return ChunkLoadCounter.lambda$pendingChunks$2((ChunkHolder)object);
    }
}

