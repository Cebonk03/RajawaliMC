package ca.spottedleaf.moonrise.patches.chunk_system.ticket;

import net.minecraft.server.level.Ticket;

public interface ChunkSystemTicket<T> extends Comparable<Ticket> {
   long moonrise$getRemoveDelay();

   void moonrise$setRemoveDelay(long var1);

   T moonrise$getIdentifier();

   void moonrise$setIdentifier(T var1);
}
