package net.kyori.adventure.text.serializer.ansi;

import java.util.Optional;
import java.util.function.Consumer;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.flattener.FlattenerListener;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.util.Services;
import net.kyori.ansi.ANSIComponentRenderer;
import net.kyori.ansi.ColorLevel;
import net.kyori.ansi.StyleOps;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;

final class ANSIComponentSerializerImpl implements ANSIComponentSerializer {
   private static final Optional<ANSIComponentSerializer.Provider> SERVICE = Services.service(ANSIComponentSerializer.Provider.class);
   static final Consumer<ANSIComponentSerializer.Builder> BUILDER = SERVICE.map(ANSIComponentSerializer.Provider::builder).orElseGet(() -> builder -> {});
   final ColorLevel colorLevel;
   final ComponentFlattener flattener;

   ANSIComponentSerializerImpl(final ColorLevel colorLevel, final ComponentFlattener flattener) {
      this.colorLevel = colorLevel;
      this.flattener = flattener;
   }

   @NotNull
   public String serialize(@NotNull final Component component) {
      ANSIComponentRenderer.ToString<Style> renderer = ANSIComponentRenderer.toString(ANSIComponentSerializerImpl.ComponentStyleOps.INSTANCE, this.colorLevel);
      this.flattener.flatten(component, new ANSIComponentSerializerImpl.ANSIFlattenerListener(renderer));
      renderer.complete();
      return renderer.asString();
   }

   static StyleOps.State mapState(final TextDecoration.State state) {
      switch (state) {
         case NOT_SET:
            return StyleOps.State.UNSET;
         case FALSE:
            return StyleOps.State.FALSE;
         case TRUE:
            return StyleOps.State.TRUE;
         default:
            throw new IllegalStateException("Decoration state is not valid");
      }
   }

   static class ANSIFlattenerListener implements FlattenerListener {
      private final ANSIComponentRenderer<Style> renderer;

      ANSIFlattenerListener(final ANSIComponentRenderer<Style> renderer) {
         this.renderer = renderer;
      }

      @Override
      public void pushStyle(@NotNull final Style style) {
         this.renderer.pushStyle(style);
      }

      @Override
      public void component(@NotNull final String text) {
         this.renderer.text(text);
      }

      @Override
      public void popStyle(@NotNull final Style style) {
         this.renderer.popStyle(style);
      }
   }

   static final class BuilderImpl implements ANSIComponentSerializer.Builder {
      private ColorLevel colorLevel = ColorLevel.compute();
      private ComponentFlattener flattener = ComponentFlattener.basic();

      BuilderImpl() {
         ANSIComponentSerializerImpl.BUILDER.accept(this);
      }

      @NotNull
      @Override
      public ANSIComponentSerializer.Builder colorLevel(@NotNull final ColorLevel colorLevel) {
         this.colorLevel = colorLevel;
         return this;
      }

      @NotNull
      @Override
      public ANSIComponentSerializer.Builder flattener(@NotNull final ComponentFlattener componentFlattener) {
         this.flattener = componentFlattener;
         return this;
      }

      @NotNull
      @Override
      public ANSIComponentSerializer build() {
         return new ANSIComponentSerializerImpl(this.colorLevel, this.flattener);
      }
   }

   static class ComponentStyleOps implements StyleOps<Style> {
      static final ANSIComponentSerializerImpl.ComponentStyleOps INSTANCE = new ANSIComponentSerializerImpl.ComponentStyleOps();

      public StyleOps.State bold(@NotNull final Style style) {
         return ANSIComponentSerializerImpl.mapState(style.decoration(TextDecoration.BOLD));
      }

      public StyleOps.State italics(@NotNull final Style style) {
         return ANSIComponentSerializerImpl.mapState(style.decoration(TextDecoration.ITALIC));
      }

      public StyleOps.State underlined(@NotNull final Style style) {
         return ANSIComponentSerializerImpl.mapState(style.decoration(TextDecoration.UNDERLINED));
      }

      public StyleOps.State strikethrough(@NotNull final Style style) {
         return ANSIComponentSerializerImpl.mapState(style.decoration(TextDecoration.STRIKETHROUGH));
      }

      public StyleOps.State obfuscated(@NotNull final Style style) {
         return ANSIComponentSerializerImpl.mapState(style.decoration(TextDecoration.OBFUSCATED));
      }

      public @Range(from = -1L, to = 16777215L) int color(@NotNull final Style style) {
         TextColor color = style.color();
         return color == null ? -1 : color.value();
      }

      @Nullable
      public String font(@NotNull final Style style) {
         Key font = style.font();
         return font == null ? null : font.asString();
      }
   }

   static final class Instances {
      static final ANSIComponentSerializer INSTANCE = ANSIComponentSerializerImpl.SERVICE
         .map(ANSIComponentSerializer.Provider::ansi)
         .orElseGet(() -> new ANSIComponentSerializerImpl(ColorLevel.compute(), ComponentFlattener.basic()));
   }
}
