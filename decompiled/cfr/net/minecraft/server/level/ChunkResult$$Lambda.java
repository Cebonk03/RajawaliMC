/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.level;

import java.util.function.Supplier;
import net.minecraft.server.level.ChunkResult;

final class ChunkResult$$Lambda
implements Supplier {
    private final String arg$1;
    private static transient /* synthetic */ String XhAIUHtFrn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChunkResult$$Lambda(String string) {
        this.arg$1 = string;
    }

    public Object get() {
        return ChunkResult.lambda$error$0(this.arg$1);
    }
}

