// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import com.google.common.collect.Maps;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.Locale;
import org.jetbrains.annotations.ApiStatus;
import java.util.Map;
import net.kyori.adventure.translation.Translatable;

public enum Difficulty implements Translatable
{
    PEACEFUL(0), 
    EASY(1), 
    NORMAL(2), 
    HARD(3);
    
    private final int value;
    private static final Map<Integer, Difficulty> BY_ID;
    
    private Difficulty(final int value) {
        this.value = value;
    }
    
    @ApiStatus.Internal
    public int getValue() {
        return this.value;
    }
    
    @NotNull
    @Override
    public String translationKey() {
        return "options.difficulty." + this.name().toLowerCase(Locale.ENGLISH);
    }
    
    @ApiStatus.Internal
    @Nullable
    public static Difficulty getByValue(final int value) {
        return Difficulty.BY_ID.get(value);
    }
    
    static {
        BY_ID = Maps.newHashMap();
        for (final Difficulty diff : values()) {
            Difficulty.BY_ID.put(diff.value, diff);
        }
    }
}
