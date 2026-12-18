package net.minecraft.world.level.material;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.world.level.block.state.StateDefinition;

// $VF: synthetic class
final class Fluid$$Lambda implements StateDefinition.Factory {
   private Fluid$$Lambda() {
   }

   @Override
   public Object create(Object var1, Reference2ObjectArrayMap var2, MapCodec var3) {
      return new FluidState((Fluid)var1, var2, var3);
   }
}
