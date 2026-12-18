package net.minecraft.world.entity;

import java.util.function.Function;

// $VF: synthetic class
final class EntityReference$$Lambda implements Function {
   private EntityReference$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((EntityReference)var1).getUUID();
   }
}
