// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.timers.TimerQueue;
import net.minecraft.world.level.border.WorldBorder;
import java.util.Optional;
import net.minecraft.world.level.GameType;
import java.util.UUID;
import java.util.Locale;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.CrashReportCategory;

public interface ServerLevelData extends WritableLevelData
{
    String getLevelName();
    
    void setThundering(final boolean p0);
    
    int getRainTime();
    
    void setRainTime(final int p0);
    
    void setThunderTime(final int p0);
    
    int getThunderTime();
    
    default void fillCrashReportCategory(final CrashReportCategory category, final LevelHeightAccessor level) {
        super.fillCrashReportCategory(category, level);
        category.setDetail("Level name", this::getLevelName);
        category.setDetail("Level game mode", () -> String.format(Locale.ROOT, "Game mode: %s (ID %d). Hardcore: %b. Commands: %b", this.getGameType().getName(), this.getGameType().getId(), this.isHardcore(), this.isAllowCommands()));
        category.setDetail("Level weather", () -> String.format(Locale.ROOT, "Rain time: %d (now: %b), thunder time: %d (now: %b)", this.getRainTime(), this.isRaining(), this.getThunderTime(), this.isThundering()));
    }
    
    int getClearWeatherTime();
    
    void setClearWeatherTime(final int p0);
    
    int getWanderingTraderSpawnDelay();
    
    void setWanderingTraderSpawnDelay(final int p0);
    
    int getWanderingTraderSpawnChance();
    
    void setWanderingTraderSpawnChance(final int p0);
    
    UUID getWanderingTraderId();
    
    void setWanderingTraderId(final UUID p0);
    
    GameType getGameType();
    
    @Deprecated
    Optional<WorldBorder.Settings> getLegacyWorldBorderSettings();
    
    @Deprecated
    void setLegacyWorldBorderSettings(final Optional<WorldBorder.Settings> p0);
    
    boolean isInitialized();
    
    void setInitialized(final boolean p0);
    
    boolean isAllowCommands();
    
    void setGameType(final GameType p0);
    
    TimerQueue<MinecraftServer> getScheduledEvents();
    
    void setGameTime(final long p0);
    
    void setDayTime(final long p0);
    
    GameRules getGameRules();
}
