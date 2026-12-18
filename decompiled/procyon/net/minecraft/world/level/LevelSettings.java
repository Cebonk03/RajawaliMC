// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.Difficulty;
import org.slf4j.Logger;

public final class LevelSettings
{
    private static final Logger LOGGER;
    public String levelName;
    private final GameType gameType;
    public boolean hardcore;
    private final Difficulty difficulty;
    private final boolean allowCommands;
    private final GameRules gameRules;
    private final WorldDataConfiguration dataConfiguration;
    
    public LevelSettings(final String levelName, final GameType gameType, final boolean hardcore, final Difficulty difficulty, final boolean allowCommands, final GameRules gameRules, final WorldDataConfiguration dataConfiguration) {
        this.levelName = levelName;
        this.gameType = gameType;
        this.hardcore = hardcore;
        this.difficulty = difficulty;
        this.allowCommands = allowCommands;
        this.gameRules = gameRules;
        this.dataConfiguration = dataConfiguration;
    }
    
    public static LevelSettings parse(final Dynamic<?> levelData, final WorldDataConfiguration dataConfiguration) {
        final GameType gameType = GameType.byId(levelData.get("GameType").asInt(0));
        final String string = levelData.get("LevelName").asString("");
        final GameType gameType2 = gameType;
        final boolean boolean1 = levelData.get("hardcore").asBoolean(false);
        final Difficulty difficulty = levelData.get("Difficulty").asNumber().map(number -> Difficulty.byId(number.byteValue())).result().orElse(Difficulty.NORMAL);
        final boolean boolean2 = levelData.get("allowCommands").asBoolean(gameType == GameType.CREATIVE);
        final DataResult<Object> parse = GameRules.codec(dataConfiguration.enabledFeatures()).parse(levelData.get("game_rules").orElseEmptyMap());
        final Logger logger = LevelSettings.LOGGER;
        Objects.requireNonNull(logger);
        return new LevelSettings(string, gameType2, boolean1, difficulty, boolean2, parse.resultOrPartial(logger::warn).orElseThrow(), dataConfiguration);
    }
    
    public String levelName() {
        return this.levelName;
    }
    
    public GameType gameType() {
        return this.gameType;
    }
    
    public boolean hardcore() {
        return this.hardcore;
    }
    
    public Difficulty difficulty() {
        return this.difficulty;
    }
    
    public boolean allowCommands() {
        return this.allowCommands;
    }
    
    public GameRules gameRules() {
        return this.gameRules;
    }
    
    public WorldDataConfiguration getDataConfiguration() {
        return this.dataConfiguration;
    }
    
    public LevelSettings withGameType(final GameType gameType) {
        return new LevelSettings(this.levelName, gameType, this.hardcore, this.difficulty, this.allowCommands, this.gameRules, this.dataConfiguration);
    }
    
    public LevelSettings withDifficulty(final Difficulty difficulty) {
        return new LevelSettings(this.levelName, this.gameType, this.hardcore, difficulty, this.allowCommands, this.gameRules, this.dataConfiguration);
    }
    
    public LevelSettings withDataConfiguration(final WorldDataConfiguration dataConfiguration) {
        return new LevelSettings(this.levelName, this.gameType, this.hardcore, this.difficulty, this.allowCommands, this.gameRules, dataConfiguration);
    }
    
    public LevelSettings copy() {
        return new LevelSettings(this.levelName, this.gameType, this.hardcore, this.difficulty, this.allowCommands, this.gameRules.copy(this.dataConfiguration.enabledFeatures()), this.dataConfiguration);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
