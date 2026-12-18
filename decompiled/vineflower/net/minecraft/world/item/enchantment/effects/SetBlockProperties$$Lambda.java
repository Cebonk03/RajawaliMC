package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;

// $VF: synthetic class
final class SetBlockProperties$$Lambda implements Function3 {
   private SetBlockProperties$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SetBlockProperties((BlockItemStateProperties)var1, (Vec3i)var2, (Optional<Holder<GameEvent>>)var3);
   }
}
