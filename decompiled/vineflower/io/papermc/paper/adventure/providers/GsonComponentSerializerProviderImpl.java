package io.papermc.paper.adventure.providers;

import java.util.function.Consumer;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer$Provider;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer.Builder;
import org.jetbrains.annotations.NotNull;

public class GsonComponentSerializerProviderImpl implements GsonComponentSerializer$Provider {
   @NotNull
   @Override
   public GsonComponentSerializer gson() {
      return GsonComponentSerializer.builder().legacyHoverEventSerializer(NBTLegacyHoverEventSerializer.INSTANCE).build();
   }

   @NotNull
   @Override
   public GsonComponentSerializer gsonLegacy() {
      return GsonComponentSerializer.builder().legacyHoverEventSerializer(NBTLegacyHoverEventSerializer.INSTANCE).downsampleColors().build();
   }

   @NotNull
   @Override
   public Consumer<GsonComponentSerializer.GsonComponentSerializer> builder() {
      return builder -> builder.legacyHoverEventSerializer(NBTLegacyHoverEventSerializer.INSTANCE);
   }
}
