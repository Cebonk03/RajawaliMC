/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.player;

import ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader;
import java.util.function.Function;

final class RegionizedPlayerChunkLoader$ViewDistanceHolder$$Lambda
implements Function {
    private final int arg$1;
    private static transient /* synthetic */ String KuYBQhIlhX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RegionizedPlayerChunkLoader$ViewDistanceHolder$$Lambda(int n) {
        this.arg$1 = n;
    }

    public Object apply(Object object) {
        return RegionizedPlayerChunkLoader.ViewDistanceHolder.lambda$setTickViewDistance$0(this.arg$1, (RegionizedPlayerChunkLoader.ViewDistances)object);
    }
}

