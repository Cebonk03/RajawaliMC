package net.minecraft.server.permissions;

import java.util.function.Function;

// $VF: synthetic class
final class PermissionCheck$Require$$Lambda implements Function {
   private PermissionCheck$Require$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new PermissionCheck.Require((Permission)var1);
   }
}
