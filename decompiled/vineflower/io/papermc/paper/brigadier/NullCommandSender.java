package io.papermc.paper.brigadier;

import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.plugin.Plugin;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@DefaultQualifier(NonNull.class)
public final class NullCommandSender implements CommandSender {
   public static final CommandSender INSTANCE = new NullCommandSender();
   private final NullCommandSender.Spigot spigot = new NullCommandSender.Spigot();

   private NullCommandSender() {
   }

   @Override
   public void sendMessage(String message) {
   }

   @Override
   public void sendMessage(String... messages) {
   }

   @Override
   public void sendMessage(@Nullable UUID sender, String message) {
   }

   @Override
   public void sendMessage(@Nullable UUID sender, String... messages) {
   }

   @Override
   public Server getServer() {
      Server server = Bukkit.getServer();
      if (server == null) {
         throw new UnsupportedOperationException("The server has not been created yet, you cannot access it at this time from the 'null' CommandSender");
      } else {
         return server;
      }
   }

   @Override
   public String getName() {
      return "";
   }

   public NullCommandSender.Spigot spigot() {
      return this.spigot;
   }

   @Override
   public Component name() {
      return Component.empty();
   }

   @Override
   public boolean isPermissionSet(String name) {
      return false;
   }

   @Override
   public boolean isPermissionSet(Permission perm) {
      return false;
   }

   @Override
   public boolean hasPermission(String name) {
      return true;
   }

   @Override
   public boolean hasPermission(Permission perm) {
      return true;
   }

   @Override
   public PermissionAttachment addAttachment(Plugin plugin, String name, boolean value) {
      throw new UnsupportedOperationException("Cannot add attachments to the 'null' CommandSender");
   }

   @Override
   public PermissionAttachment addAttachment(Plugin plugin) {
      throw new UnsupportedOperationException("Cannot add attachments to the 'null' CommandSender");
   }

   @Nullable
   @Override
   public PermissionAttachment addAttachment(Plugin plugin, String name, boolean value, int ticks) {
      throw new UnsupportedOperationException("Cannot add attachments to the 'null' CommandSender");
   }

   @Nullable
   @Override
   public PermissionAttachment addAttachment(Plugin plugin, int ticks) {
      throw new UnsupportedOperationException("Cannot add attachments to the 'null' CommandSender");
   }

   @Override
   public void removeAttachment(PermissionAttachment attachment) {
      throw new UnsupportedOperationException("Cannot add attachments to the 'null' CommandSender");
   }

   @Override
   public void recalculatePermissions() {
   }

   @Override
   public Set<PermissionAttachmentInfo> getEffectivePermissions() {
      throw new UnsupportedOperationException("Cannot remove attachments from the 'null' CommandSender");
   }

   @Override
   public boolean isOp() {
      return true;
   }

   @Override
   public void setOp(boolean value) {
   }

   public final class Spigot extends CommandSender.Spigot {
      @Override
      public void sendMessage(@NotNull BaseComponent component) {
      }

      @Override
      public void sendMessage(@NotNull @NonNull BaseComponent... components) {
      }

      @Override
      public void sendMessage(@Nullable UUID sender, @NotNull BaseComponent component) {
      }

      @Override
      public void sendMessage(@Nullable UUID sender, @NotNull @NonNull BaseComponent... components) {
      }
   }
}
