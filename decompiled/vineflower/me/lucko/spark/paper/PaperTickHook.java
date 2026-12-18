package me.lucko.spark.paper;

import me.lucko.spark.paper.common.tick.AbstractTickHook;
import me.lucko.spark.paper.common.tick.TickHook;
import org.bukkit.event.Listener;

public class PaperTickHook extends AbstractTickHook implements TickHook, Listener {
   private boolean open = false;

   @Override
   public void start() {
      this.open = true;
   }

   @Override
   public void close() {
      this.open = false;
   }

   @Override
   public void onTick() {
      if (this.open) {
         super.onTick();
      }
   }
}
