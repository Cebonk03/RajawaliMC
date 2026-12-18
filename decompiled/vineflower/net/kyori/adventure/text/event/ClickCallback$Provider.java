package net.kyori.adventure.text.event;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.event.ClickCallback.Options;
import net.kyori.adventure.util.PlatformAPI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

@PlatformAPI
@Internal
public interface ClickCallback$Provider {
   @NotNull
   ClickEvent create(@NotNull final ClickCallback<Audience> callback, @NotNull final ClickCallback.ClickCallback options);
}
