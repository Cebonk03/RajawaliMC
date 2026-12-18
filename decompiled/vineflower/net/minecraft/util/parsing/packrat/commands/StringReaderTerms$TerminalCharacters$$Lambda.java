package net.minecraft.util.parsing.packrat.commands;

import it.unimi.dsi.fastutil.chars.CharList;
import java.util.stream.Stream;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.SuggestionSupplier;

// $VF: synthetic class
final class StringReaderTerms$TerminalCharacters$$Lambda implements SuggestionSupplier {
   private final CharList arg$1;

   private StringReaderTerms$TerminalCharacters$$Lambda(CharList var1) {
      this.arg$1 = var1;
   }

   @Override
   public Stream possibleValues(ParseState var1) {
      return StringReaderTerms.TerminalCharacters.lambda$new$0(this.arg$1, var1);
   }
}
