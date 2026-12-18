package ca.spottedleaf.moonrise.patches.chunk_system.ticket;

import java.util.Comparator;
import net.minecraft.server.level.TicketType;

public interface ChunkSystemTicketType<T> {
   long COUNTER_TYPE_FORCED = 0L;
   long COUNTER_TYPE_KEEP_DIMENSION_ACTIVE = 1L;
   long COUNTER_TYPER_NATURAL_SPAWNING_FORCED = 2L;

   static <T> TicketType create(String name, Comparator<T> identifierComparator) {
      return create(name, identifierComparator, 0L);
   }

   static <T> TicketType create(String name, Comparator<T> identifierComparator, long timeout) {
      return create(name, identifierComparator, timeout, 6);
   }

   static <T> TicketType create(String name, Comparator<T> identifierComparator, long timeout, int flags) {
      TicketType ret = new TicketType(timeout, flags);
      ret.moonrise$setIdentifierComparator(identifierComparator);
      return ret;
   }

   long moonrise$getId();

   Comparator<T> moonrise$getIdentifierComparator();

   void moonrise$setIdentifierComparator(Comparator<T> var1);

   long[] moonrise$getCounterTypes();

   void moonrise$setTimeout(long var1);
}
