package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function6;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class ReplaceDisk$$Lambda implements Function6 {
   private ReplaceDisk$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new ReplaceDisk(
         (LevelBasedValue)var1, (LevelBasedValue)var2, (Vec3i)var3, (Optional<BlockPredicate>)var4, (BlockStateProvider)var5, (Optional<Holder<GameEvent>>)var6
      );
   }
}
