package net.kyori.ansi;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface ANSIComponentRenderer<S> {
   @NotNull
   static <T> ANSIComponentRenderer.ToString<T> toString(@NotNull final StyleOps<T> ops) {
      return toString(ops, ColorLevel.compute());
   }

   @NotNull
   static <T> ANSIComponentRenderer.ToString<T> toString(@NotNull final StyleOps<T> ops, @NotNull final ColorLevel colorLevel) {
      return new ANSIComponentRendererImpl.ToString<>(ops, colorLevel);
   }

   @NotNull
   static <T> ANSIComponentRenderer.ToStringBuilder<T> toStringBuilder(@NotNull final StyleOps<T> ops) {
      return toStringBuilder(ops, ColorLevel.compute());
   }

   @NotNull
   static <T> ANSIComponentRenderer.ToStringBuilder<T> toStringBuilder(@NotNull final StyleOps<T> ops, @NotNull final ColorLevel colorLevel) {
      return new ANSIComponentRendererImpl.ToStringBuilder<>(ops, colorLevel);
   }

   @NotNull
   ANSIComponentRenderer<S> pushStyle(@NotNull final S style);

   @NotNull
   ANSIComponentRenderer<S> text(@NotNull final String text);

   @NotNull
   ANSIComponentRenderer<S> popStyle(@NotNull final S style);

   @NotNull
   ANSIComponentRenderer<S> complete();

   interface ToString<S> extends ANSIComponentRenderer<S> {
      @Contract(pure = false)
      @NotNull
      String asString();
   }

   interface ToStringBuilder<S> extends ANSIComponentRenderer<S> {
      void builder(@NotNull final StringBuilder builder);

      @Contract(pure = true)
      @NotNull
      StringBuilder builder();
   }
}
