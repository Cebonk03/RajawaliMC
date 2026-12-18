package net.minecraft.core;

import com.mojang.util.UndashedUuid;
import java.util.UUID;
import java.util.function.Function;

// $VF: synthetic class
final class UUIDUtil$$Lambda implements Function {
   private UUIDUtil$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return UndashedUuid.toString((UUID)var1);
   }
}
