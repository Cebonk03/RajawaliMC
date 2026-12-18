// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.server;

public interface ChunkSystemMinecraftServer
{
    void moonrise$setChunkSystemCrash(final Throwable p0);
    
    void moonrise$executeMidTickTasks();
    
    void moonrise$issueEmergencySave();
}
