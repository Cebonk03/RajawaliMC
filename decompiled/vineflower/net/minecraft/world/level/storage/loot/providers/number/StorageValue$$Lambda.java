package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.BiFunction;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class StorageValue$$Lambda implements BiFunction {
   private StorageValue$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new StorageValue((Identifier)var1, (NbtPathArgument.NbtPath)var2);
   }
}
