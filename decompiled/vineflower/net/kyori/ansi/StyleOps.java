package net.kyori.ansi;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;

public interface StyleOps<S> {
   int COLOR_UNSET = -1;

   StyleOps.State bold(@NotNull final S style);

   StyleOps.State italics(@NotNull final S style);

   StyleOps.State underlined(@NotNull final S style);

   StyleOps.State strikethrough(@NotNull final S style);

   StyleOps.State obfuscated(@NotNull final S style);

   @Range(from = -1L, to = 16777215L) int color(@NotNull final S style);

   @Nullable
   String font(@NotNull final S style);

   enum State {
      TRUE,
      FALSE,
      UNSET;
   }
}
