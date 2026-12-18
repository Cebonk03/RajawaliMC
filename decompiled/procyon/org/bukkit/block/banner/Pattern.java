// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.banner;

import com.google.common.collect.ImmutableMap;
import java.util.NoSuchElementException;
import com.google.common.base.Preconditions;
import org.bukkit.NamespacedKey;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Bukkit;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.bukkit.DyeColor;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@SerializableAs("Pattern")
public class Pattern implements ConfigurationSerializable
{
    private static final String COLOR = "color";
    private static final String PATTERN = "pattern";
    private final DyeColor color;
    private final PatternType pattern;
    
    public Pattern(@NotNull final DyeColor color, @NotNull final PatternType pattern) {
        this.color = color;
        this.pattern = pattern;
    }
    
    public Pattern(@NotNull final Map<String, Object> map) {
        this.color = DyeColor.legacyValueOf(getString(map, "color"));
        final String value = getString(map, "pattern");
        PatternType patternType = PatternType.getByIdentifier(value);
        if (patternType == null) {
            patternType = Bukkit.getUnsafe().get(RegistryKey.BANNER_PATTERN, NamespacedKey.fromString(value));
        }
        Preconditions.checkNotNull(patternType, "Pattern type for key %s cannot be null", value);
        this.pattern = patternType;
    }
    
    private static String getString(@NotNull final Map<?, ?> map, @NotNull final Object key) {
        final Object str = map.get(key);
        if (str instanceof final String s) {
            return s;
        }
        throw new NoSuchElementException(String.valueOf(map) + " does not contain " + String.valueOf(key));
    }
    
    @NotNull
    @Override
    public Map<String, Object> serialize() {
        return (Map<String, Object>)ImmutableMap.of("color", this.color.toString(), "pattern", this.pattern.getKey().toString());
    }
    
    @NotNull
    public DyeColor getColor() {
        return this.color;
    }
    
    @NotNull
    public PatternType getPattern() {
        return this.pattern;
    }
    
    @Override
    public int hashCode() {
        int hash = 3;
        hash = 97 * hash + ((this.color != null) ? this.color.hashCode() : 0);
        hash = 97 * hash + ((this.pattern != null) ? this.pattern.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        final Pattern other = (Pattern)obj;
        return this.color == other.color && this.pattern == other.pattern;
    }
}
