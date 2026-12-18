package net.minecraft.server.packs.repository;

import java.util.function.Function;

// $VF: synthetic class
final class PackRepository$$Lambda implements Function {
   private PackRepository$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Pack)var1).open();
   }
}
