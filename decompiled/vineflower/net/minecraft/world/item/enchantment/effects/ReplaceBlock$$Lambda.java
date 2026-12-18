package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class ReplaceBlock$$Lambda implements Function4 {
   private ReplaceBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new ReplaceBlock((Vec3i)var1, (Optional<BlockPredicate>)var2, (BlockStateProvider)var3, (Optional<Holder<GameEvent>>)var4);
   }
}
