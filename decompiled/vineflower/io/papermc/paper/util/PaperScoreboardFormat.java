package io.papermc.paper.util;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.scoreboard.numbers.FixedFormat;
import io.papermc.paper.scoreboard.numbers.StyledFormat;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.network.chat.numbers.NumberFormat;

public final class PaperScoreboardFormat {
   private PaperScoreboardFormat() {
   }

   public static NumberFormat asVanilla(io.papermc.paper.scoreboard.numbers.NumberFormat format) {
      NumberFormat vanilla;
      if (format instanceof StyledFormat styled) {
         vanilla = new net.minecraft.network.chat.numbers.StyledFormat(PaperAdventure.asVanilla(styled.style()));
      } else if (format instanceof FixedFormat fixed) {
         vanilla = new net.minecraft.network.chat.numbers.FixedFormat(PaperAdventure.asVanilla(fixed.component()));
      } else {
         if (!format.equals(io.papermc.paper.scoreboard.numbers.NumberFormat.blank())) {
            throw new IllegalArgumentException("Unknown format type " + format.getClass());
         }

         vanilla = BlankFormat.INSTANCE;
      }

      return vanilla;
   }

   public static io.papermc.paper.scoreboard.numbers.NumberFormat asPaper(NumberFormat vanilla) {
      if (vanilla instanceof net.minecraft.network.chat.numbers.StyledFormat styled) {
         return io.papermc.paper.scoreboard.numbers.NumberFormat.styled(PaperAdventure.asAdventure(styled.style()));
      } else if (vanilla instanceof net.minecraft.network.chat.numbers.FixedFormat fixed) {
         return io.papermc.paper.scoreboard.numbers.NumberFormat.fixed(PaperAdventure.asAdventure(fixed.value()));
      } else if (vanilla instanceof BlankFormat) {
         return io.papermc.paper.scoreboard.numbers.NumberFormat.blank();
      } else {
         throw new IllegalArgumentException("Unknown format type " + vanilla.getClass());
      }
   }
}
