package net.kyori.adventure.text.serializer.gson;

import java.util.function.Consumer;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer.Builder;
import net.kyori.adventure.util.PlatformAPI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

@PlatformAPI
@Internal
public interface GsonComponentSerializer$Provider {
   @PlatformAPI
   @Internal
   @NotNull
   GsonComponentSerializer gson();

   @PlatformAPI
   @Internal
   @NotNull
   GsonComponentSerializer gsonLegacy();

   @PlatformAPI
   @Internal
   @NotNull
   Consumer<GsonComponentSerializer.GsonComponentSerializer> builder();
}
