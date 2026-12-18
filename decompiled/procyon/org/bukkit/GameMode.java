// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import com.google.common.collect.Maps;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import net.kyori.adventure.translation.Translatable;

public enum GameMode implements Translatable
{
    CREATIVE(1), 
    SURVIVAL(0), 
    ADVENTURE(2), 
    SPECTATOR(3);
    
    private final int value;
    private static final Map<Integer, GameMode> BY_ID;
    private final String translationKey;
    
    @NotNull
    @Override
    public String translationKey() {
        return this.translationKey;
    }
    
    private GameMode(final int value) {
        this.value = value;
        this.translationKey = "gameMode." + this.name().toLowerCase(Locale.ENGLISH);
    }
    
    @ApiStatus.Internal
    public int getValue() {
        return this.value;
    }
    
    @ApiStatus.Internal
    @Nullable
    public static GameMode getByValue(final int value) {
        return GameMode.BY_ID.get(value);
    }
    
    public boolean isInvulnerable() {
        return this == GameMode.CREATIVE || this == GameMode.SPECTATOR;
    }
    
    static {
        BY_ID = Maps.newHashMap();
        for (final GameMode mode : values()) {
            GameMode.BY_ID.put(mode.getValue(), mode);
        }
    }
}
