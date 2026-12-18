package ca.spottedleaf.moonrise.patches.chunk_system.server;

public interface ChunkSystemMinecraftServer {
   void moonrise$setChunkSystemCrash(Throwable var1);

   void moonrise$executeMidTickTasks();

   void moonrise$issueEmergencySave();
}
