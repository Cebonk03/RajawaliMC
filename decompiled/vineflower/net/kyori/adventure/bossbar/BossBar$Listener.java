package net.kyori.adventure.bossbar;

import java.util.Set;
import net.kyori.adventure.bossbar.BossBar.Flag;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;
import org.jetbrains.annotations.ApiStatus.ScheduledForRemoval;

@OverrideOnly
public interface BossBar$Listener {
   default void bossBarNameChanged(@NotNull final BossBar bar, @NotNull final Component oldName, @NotNull final Component newName) {
   }

   default void bossBarProgressChanged(@NotNull final BossBar bar, final float oldProgress, final float newProgress) {
      this.bossBarPercentChanged(bar, oldProgress, newProgress);
   }

   @Deprecated
   @ScheduledForRemoval(inVersion = "5.0.0")
   default void bossBarPercentChanged(@NotNull final BossBar bar, final float oldProgress, final float newProgress) {
   }

   default void bossBarColorChanged(@NotNull final BossBar bar, @NotNull final BossBar.BossBar$Color oldColor, @NotNull final BossBar.BossBar$Color newColor) {
   }

   default void bossBarOverlayChanged(
      @NotNull final BossBar bar, @NotNull final BossBar.BossBar$Overlay oldOverlay, @NotNull final BossBar.BossBar$Overlay newOverlay
   ) {
   }

   default void bossBarFlagsChanged(
      @NotNull final BossBar bar, @NotNull final Set<BossBar.BossBar> flagsAdded, @NotNull final Set<BossBar.BossBar> flagsRemoved
   ) {
   }
}
