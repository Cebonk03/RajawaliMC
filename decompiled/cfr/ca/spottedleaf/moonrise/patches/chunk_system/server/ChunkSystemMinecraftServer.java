/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.server;

public interface ChunkSystemMinecraftServer {
    public void moonrise$setChunkSystemCrash(Throwable var1);

    public void moonrise$executeMidTickTasks();

    public void moonrise$issueEmergencySave();
}

