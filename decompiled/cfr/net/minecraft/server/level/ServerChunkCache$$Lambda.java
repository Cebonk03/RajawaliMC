/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.level;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.NaturalSpawner;

final class ServerChunkCache$$Lambda
implements NaturalSpawner.ChunkGetter {
    private final ServerChunkCache arg$1;
    private static transient /* synthetic */ String mzIXbadSFw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerChunkCache$$Lambda(ServerChunkCache serverChunkCache) {
        this.arg$1 = serverChunkCache;
    }

    public void query(long l, Consumer consumer) {
        this.arg$1.getFullChunk(l, consumer);
    }
}

