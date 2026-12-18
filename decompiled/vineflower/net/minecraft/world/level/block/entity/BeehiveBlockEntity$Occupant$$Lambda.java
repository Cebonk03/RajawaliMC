package net.minecraft.world.level.block.entity;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;

// $VF: synthetic class
final class BeehiveBlockEntity$Occupant$$Lambda implements Function3 {
   private BeehiveBlockEntity$Occupant$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new BeehiveBlockEntity.Occupant((TypedEntityData<EntityType<?>>)var1, (Integer)var2, (Integer)var3);
   }
}
