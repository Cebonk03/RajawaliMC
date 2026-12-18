package com.universeprojects.version;

import com.destroystokyo.paper.util.VersionFetcher;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

public class UniverseVersionFetcher implements VersionFetcher {
   @Override
   public long getCacheTime() {
      return -1L;
   }

   @Override
   public Component getVersionMessage() {
      return Component.text("UniverseSpigot-" + Bukkit.getVersion());
   }

   @NotNull
   @Override
   public Component getVersionMessage(@NotNull String serverVersion) {
      return Component.text("UniverseSpigot-" + serverVersion);
   }
}
