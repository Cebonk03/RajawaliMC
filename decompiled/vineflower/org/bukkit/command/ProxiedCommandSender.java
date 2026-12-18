package org.bukkit.command;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.audience.ForwardingAudience;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

public interface ProxiedCommandSender extends CommandSender, ForwardingAudience.Single {
   @NotNull
   CommandSender getCaller();

   @NotNull
   CommandSender getCallee();

   @Override
   default void sendMessage(@NotNull Identity source, @NotNull Component message, @NotNull MessageType type) {
      ForwardingAudience.Single.super.sendMessage(source, message, type);
   }

   @NotNull
   @Override
   default Audience audience() {
      return this.getCaller();
   }
}
