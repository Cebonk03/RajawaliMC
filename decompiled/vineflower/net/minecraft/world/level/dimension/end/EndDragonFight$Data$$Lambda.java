package net.minecraft.world.level.dimension.end;

import com.mojang.datafixers.util.Function7;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;

// $VF: synthetic class
final class EndDragonFight$Data$$Lambda implements Function7 {
   private EndDragonFight$Data$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7) {
      return new EndDragonFight.Data(
         (Boolean)var1, (Boolean)var2, (Boolean)var3, (Boolean)var4, (Optional<UUID>)var5, (Optional<BlockPos>)var6, (Optional<List<Integer>>)var7
      );
   }
}
