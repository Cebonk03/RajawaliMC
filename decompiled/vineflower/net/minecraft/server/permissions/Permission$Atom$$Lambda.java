package net.minecraft.server.permissions;

import java.util.function.Function;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class Permission$Atom$$Lambda implements Function {
   private Permission$Atom$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new Permission.Atom((Identifier)var1);
   }
}
