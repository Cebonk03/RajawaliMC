package net.kyori.adventure.text.serializer.ansi;

import java.util.function.Consumer;
import net.kyori.adventure.builder.AbstractBuilder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.serializer.ComponentEncoder;
import net.kyori.adventure.util.PlatformAPI;
import net.kyori.ansi.ColorLevel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface ANSIComponentSerializer extends ComponentEncoder<Component, String> {
   @NotNull
   static ANSIComponentSerializer ansi() {
      return ANSIComponentSerializerImpl.Instances.INSTANCE;
   }

   static ANSIComponentSerializer.@NotNull Builder builder() {
      return new ANSIComponentSerializerImpl.BuilderImpl();
   }

   interface Builder extends AbstractBuilder<ANSIComponentSerializer> {
      @NotNull
      ANSIComponentSerializer.Builder colorLevel(@NotNull final ColorLevel colorLevel);

      @NotNull
      ANSIComponentSerializer.Builder flattener(@NotNull final ComponentFlattener componentFlattener);

      @NotNull
      ANSIComponentSerializer build();
   }

   @PlatformAPI
   @Internal
   interface Provider {
      @PlatformAPI
      @Internal
      @NotNull
      ANSIComponentSerializer ansi();

      @PlatformAPI
      @Internal
      @NotNull
      Consumer<ANSIComponentSerializer.Builder> builder();
   }
}
