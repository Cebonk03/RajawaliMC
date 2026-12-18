// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import net.minecraft.world.flag.FeatureFlagSet;
import com.mojang.serialization.Lifecycle;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.nbt.CompoundTag;
import java.util.Locale;
import net.minecraft.CrashReportCategory;
import java.util.Set;
import net.minecraft.world.level.WorldDataConfiguration;

public interface WorldData
{
    public static final int ANVIL_VERSION_ID = 19133;
    public static final int MCREGION_VERSION_ID = 19132;
    
    WorldDataConfiguration getDataConfiguration();
    
    void setDataConfiguration(final WorldDataConfiguration p0);
    
    boolean wasModded();
    
    Set<String> getKnownServerBrands();
    
    Set<String> getRemovedFeatureFlags();
    
    void setModdedInfo(final String p0, final boolean p1);
    
    default void fillCrashReportCategory(final CrashReportCategory category) {
        category.setDetail("Known server brands", () -> String.join(", ", this.getKnownServerBrands()));
        category.setDetail("Removed feature flags", () -> String.join(", ", this.getRemovedFeatureFlags()));
        category.setDetail("Level was modded", () -> Boolean.toString(this.wasModded()));
        category.setDetail("Level storage version", () -> {
            final int version = this.getVersion();
            return String.format(Locale.ROOT, "0x%05X - %s", version, this.getStorageVersionName(version));
        });
    }
    
    default String getStorageVersionName(final int storageVersionId) {
        switch (storageVersionId) {
            case 19132: {
                return "McRegion";
            }
            case 19133: {
                return "Anvil";
            }
            default: {
                return "Unknown?";
            }
        }
    }
    
    CompoundTag getCustomBossEvents();
    
    void setCustomBossEvents(final CompoundTag p0);
    
    ServerLevelData overworldData();
    
    LevelSettings getLevelSettings();
    
    CompoundTag createTag(final RegistryAccess p0, final CompoundTag p1);
    
    boolean isHardcore();
    
    int getVersion();
    
    String getLevelName();
    
    GameType getGameType();
    
    void setGameType(final GameType p0);
    
    boolean isAllowCommands();
    
    Difficulty getDifficulty();
    
    void setDifficulty(final Difficulty p0);
    
    boolean isDifficultyLocked();
    
    void setDifficultyLocked(final boolean p0);
    
    GameRules getGameRules();
    
    CompoundTag getLoadedPlayerTag();
    
    EndDragonFight.Data endDragonFightData();
    
    void setEndDragonFightData(final EndDragonFight.Data p0);
    
    WorldOptions worldGenOptions();
    
    boolean isFlatWorld();
    
    boolean isDebugWorld();
    
    Lifecycle worldGenSettingsLifecycle();
    
    default FeatureFlagSet enabledFeatures() {
        return this.getDataConfiguration().enabledFeatures();
    }
}
