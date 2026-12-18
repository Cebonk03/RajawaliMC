package net.minecraft.commands;

import io.papermc.paper.brigadier.NullCommandSender;
import net.minecraft.network.chat.Component;
import org.bukkit.command.CommandSender;

public interface CommandSource {
   CommandSource NULL = new CommandSource() {
      @Override
      public void sendSystemMessage(Component message) {
      }

      @Override
      public boolean acceptsSuccess() {
         return false;
      }

      @Override
      public boolean acceptsFailure() {
         return false;
      }

      @Override
      public boolean shouldInformAdmins() {
         return false;
      }

      @Override
      public CommandSender getBukkitSender(CommandSourceStack stack) {
         return NullCommandSender.INSTANCE;
      }
   };

   void sendSystemMessage(Component var1);

   boolean acceptsSuccess();

   boolean acceptsFailure();

   boolean shouldInformAdmins();

   default boolean alwaysAccepts() {
      return false;
   }

   CommandSender getBukkitSender(CommandSourceStack var1);
}
