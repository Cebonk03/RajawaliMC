package io.papermc.paper.chat;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;
import org.jspecify.annotations.NullMarked;

@NullMarked
@FunctionalInterface
public interface ChatRenderer {
   @OverrideOnly
   Component render(Player var1, Component var2, Component var3, Audience var4);

   static ChatRenderer defaultRenderer() {
      return new ViewerUnawareImpl.Default((source, sourceDisplayName, message) -> Component.translatable("chat.type.text", sourceDisplayName, message));
   }

   static ChatRenderer viewerUnaware(ChatRenderer.ViewerUnaware renderer) {
      return new ViewerUnawareImpl(renderer);
   }

   @Internal
   sealed interface Default extends ChatRenderer, ChatRenderer.ViewerUnaware permits ViewerUnawareImpl.Default {
   }

   interface ViewerUnaware {
      @OverrideOnly
      Component render(Player var1, Component var2, Component var3);
   }
}
