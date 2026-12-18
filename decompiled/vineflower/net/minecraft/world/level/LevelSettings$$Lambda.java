package net.minecraft.world.level;

import java.util.function.Consumer;
import org.slf4j.Logger;

// $VF: synthetic class
final class LevelSettings$$Lambda implements Consumer {
   private final Logger arg$1;

   private LevelSettings$$Lambda(Logger var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.warn((String)var1);
   }
}
