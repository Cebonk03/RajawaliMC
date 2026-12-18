package net.minecraft.network.chat.contents;

import com.mojang.datafixers.util.Either;
import java.util.function.BiFunction;
import net.minecraft.commands.arguments.selector.SelectorPattern;

// $VF: synthetic class
final class ScoreContents$$Lambda implements BiFunction {
   private ScoreContents$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ScoreContents((Either<SelectorPattern, String>)var1, (String)var2);
   }
}
