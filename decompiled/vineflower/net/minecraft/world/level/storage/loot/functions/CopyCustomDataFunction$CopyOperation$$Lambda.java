package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import net.minecraft.commands.arguments.NbtPathArgument;

// $VF: synthetic class
final class CopyCustomDataFunction$CopyOperation$$Lambda implements Function3 {
   private CopyCustomDataFunction$CopyOperation$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new CopyCustomDataFunction.CopyOperation((NbtPathArgument.NbtPath)var1, (NbtPathArgument.NbtPath)var2, (CopyCustomDataFunction.MergeStrategy)var3);
   }
}
