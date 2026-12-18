package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class MangroveRootPlacer$$Lambda implements Function4 {
   private MangroveRootPlacer$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new MangroveRootPlacer((IntProvider)var1, (BlockStateProvider)var2, (Optional<AboveRootPlacement>)var3, (MangroveRootPlacement)var4);
   }
}
