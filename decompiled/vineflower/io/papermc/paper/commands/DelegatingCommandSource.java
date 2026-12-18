package io.papermc.paper.commands;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import org.bukkit.command.CommandSender;

public class DelegatingCommandSource implements CommandSource {
   private final CommandSource delegate;

   public DelegatingCommandSource(CommandSource delegate) {
      this.delegate = delegate;
   }

   @Override
   public void sendSystemMessage(Component message) {
      this.delegate.sendSystemMessage(message);
   }

   @Override
   public boolean acceptsSuccess() {
      return this.delegate.acceptsSuccess();
   }

   @Override
   public boolean acceptsFailure() {
      return this.delegate.acceptsFailure();
   }

   @Override
   public boolean shouldInformAdmins() {
      return this.delegate.shouldInformAdmins();
   }

   @Override
   public CommandSender getBukkitSender(CommandSourceStack wrapper) {
      return this.delegate.getBukkitSender(wrapper);
   }
}
