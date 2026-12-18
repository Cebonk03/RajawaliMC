package net.minecraft.world.level.storage;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.GlobalPos;

// $VF: synthetic class
final class LevelData$RespawnData$$Lambda implements Function3 {
   private LevelData$RespawnData$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new LevelData.RespawnData((GlobalPos)var1, (Float)var2, (Float)var3);
   }
}
