package io.papermc.paper.adventure.providers;

import io.papermc.paper.adventure.PaperAdventure;
import java.util.function.Consumer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;

public class PlainTextComponentSerializerProviderImpl implements PlainTextComponentSerializer.Provider {
   @NotNull
   @Override
   public PlainTextComponentSerializer plainTextSimple() {
      return PlainTextComponentSerializer.builder().flattener(PaperAdventure.FLATTENER).build();
   }

   @NotNull
   @Override
   public Consumer<PlainTextComponentSerializer.Builder> plainText() {
      return builder -> builder.flattener(PaperAdventure.FLATTENER);
   }
}
