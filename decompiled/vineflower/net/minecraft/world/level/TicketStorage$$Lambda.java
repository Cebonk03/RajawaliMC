package net.minecraft.world.level;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.server.level.Ticket;

// $VF: synthetic class
final class TicketStorage$$Lambda implements BiConsumer {
   private final List arg$1;

   private TicketStorage$$Lambda(List var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      TicketStorage.lambda$packTickets$2(this.arg$1, (ChunkPos)var1, (Ticket)var2);
   }
}
