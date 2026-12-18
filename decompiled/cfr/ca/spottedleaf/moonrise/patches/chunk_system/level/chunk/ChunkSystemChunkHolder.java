/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.level.chunk;

import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;

public interface ChunkSystemChunkHolder {
    public NewChunkHolder moonrise$getRealChunkHolder();

    public void moonrise$setRealChunkHolder(NewChunkHolder var1);

    public void moonrise$addReceivedChunk(ServerPlayer var1);

    public void moonrise$removeReceivedChunk(ServerPlayer var1);

    public boolean moonrise$hasChunkBeenSent();

    public boolean moonrise$hasChunkBeenSent(ServerPlayer var1);

    public List<ServerPlayer> moonrise$getPlayers(boolean var1);

    public LevelChunk moonrise$getFullChunk();
}

