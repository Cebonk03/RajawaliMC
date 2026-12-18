package io.papermc.paper.adventure.providers;

import io.papermc.paper.adventure.BossBarImplementationImpl;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBarImplementation;
import org.jetbrains.annotations.NotNull;

public class BossBarImplementationProvider implements BossBarImplementation.Provider {
   @NotNull
   @Override
   public BossBarImplementation create(@NotNull BossBar bar) {
      return new BossBarImplementationImpl(bar);
   }
}
