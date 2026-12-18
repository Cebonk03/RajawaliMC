/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.player;

import ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader;

public interface ChunkSystemServerPlayer {
    public boolean moonrise$isRealPlayer();

    public void moonrise$setRealPlayer(boolean var1);

    public RegionizedPlayerChunkLoader.PlayerChunkLoaderData moonrise$getChunkLoader();

    public void moonrise$setChunkLoader(RegionizedPlayerChunkLoader.PlayerChunkLoaderData var1);

    public RegionizedPlayerChunkLoader.ViewDistanceHolder moonrise$getViewDistanceHolder();
}

