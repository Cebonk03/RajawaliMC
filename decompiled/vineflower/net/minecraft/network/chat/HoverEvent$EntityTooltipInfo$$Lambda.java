package net.minecraft.network.chat;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.entity.EntityType;

// $VF: synthetic class
final class HoverEvent$EntityTooltipInfo$$Lambda implements Function3 {
   private HoverEvent$EntityTooltipInfo$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new HoverEvent.EntityTooltipInfo((EntityType<?>)var1, (UUID)var2, (Optional<Component>)var3);
   }
}
