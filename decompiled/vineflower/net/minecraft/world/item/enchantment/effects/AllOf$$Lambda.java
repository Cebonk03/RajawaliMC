package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;

// $VF: synthetic class
final class AllOf$$Lambda implements Function {
   private final Codec arg$1;
   private final Function arg$2;
   private final Function arg$3;

   private AllOf$$Lambda(Codec var1, Function var2, Function var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object apply(Object var1) {
      return AllOf.lambda$codec$0(this.arg$1, this.arg$2, this.arg$3, (RecordCodecBuilder.Instance)var1);
   }
}
