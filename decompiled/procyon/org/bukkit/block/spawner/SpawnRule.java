// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.spawner;

import java.util.LinkedHashMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import com.google.common.base.Preconditions;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@SerializableAs("SpawnRule")
public class SpawnRule implements Cloneable, ConfigurationSerializable
{
    private int minBlockLight;
    private int maxBlockLight;
    private int minSkyLight;
    private int maxSkyLight;
    
    public SpawnRule(final int minBlockLight, final int maxBlockLight, final int minSkyLight, final int maxSkyLight) {
        Preconditions.checkArgument(minBlockLight <= maxBlockLight, "minBlockLight must be <= maxBlockLight (%s <= %s)", minBlockLight, maxBlockLight);
        Preconditions.checkArgument(minSkyLight <= maxSkyLight, "minSkyLight must be <= maxSkyLight (%s <= %s)", minSkyLight, maxSkyLight);
        Preconditions.checkArgument(minBlockLight >= 0, "minBlockLight must be >= 0 (given %s)", minBlockLight);
        Preconditions.checkArgument(maxBlockLight >= 0, "maxBlockLight must be >= 0 (given %s)", maxBlockLight);
        Preconditions.checkArgument(minSkyLight >= 0, "minSkyLight must be >= 0 (given %s)", minSkyLight);
        Preconditions.checkArgument(maxSkyLight >= 0, "maxSkyLight must be >= 0 (given %s)", maxSkyLight);
        this.minBlockLight = minBlockLight;
        this.maxBlockLight = maxBlockLight;
        this.minSkyLight = minSkyLight;
        this.maxSkyLight = maxSkyLight;
    }
    
    public int getMinBlockLight() {
        return this.minBlockLight;
    }
    
    public void setMinBlockLight(final int minBlockLight) {
        Preconditions.checkArgument(minBlockLight >= 0, "minBlockLight must be >= 0 (given %s)", minBlockLight);
        Preconditions.checkArgument(minBlockLight <= this.maxBlockLight, "minBlockLight must be <= maxBlockLight (%s <= %s)", minBlockLight, this.maxBlockLight);
        this.minBlockLight = minBlockLight;
    }
    
    public int getMaxBlockLight() {
        return this.maxBlockLight;
    }
    
    public void setMaxBlockLight(final int maxBlockLight) {
        Preconditions.checkArgument(maxBlockLight >= 0, "maxBlockLight must be >= 0 (given %s)", maxBlockLight);
        this.maxBlockLight = maxBlockLight;
    }
    
    public int getMinSkyLight() {
        return this.minSkyLight;
    }
    
    public void setMinSkyLight(final int minSkyLight) {
        Preconditions.checkArgument(minSkyLight >= 0, "minSkyLight must be >= 0 (given %s)", minSkyLight);
        Preconditions.checkArgument(minSkyLight <= this.maxSkyLight, "minSkyLight must be <= maxSkyLight (%s <= %s)", minSkyLight, this.maxSkyLight);
        this.minSkyLight = minSkyLight;
    }
    
    public int getMaxSkyLight() {
        return this.maxSkyLight;
    }
    
    public void setMaxSkyLight(final int maxSkyLight) {
        Preconditions.checkArgument(maxSkyLight >= 0, "maxSkyLight must be >= 0 (given %s)", maxSkyLight);
        this.maxSkyLight = maxSkyLight;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (!(obj instanceof SpawnRule)) {
            return false;
        }
        final SpawnRule other = (SpawnRule)obj;
        return this.minBlockLight == other.minBlockLight && this.maxBlockLight == other.maxBlockLight && this.minSkyLight == other.minSkyLight && this.maxSkyLight == other.maxSkyLight;
    }
    
    @Override
    public int hashCode() {
        int hash = this.minBlockLight;
        hash = (hash << 4) + this.maxBlockLight;
        hash = (hash << 4) + this.minSkyLight;
        hash = (hash << 4) + this.maxSkyLight;
        return hash;
    }
    
    @NotNull
    public SpawnRule clone() {
        try {
            return (SpawnRule)super.clone();
        }
        catch (final CloneNotSupportedException e) {
            throw new Error(e);
        }
    }
    
    @NotNull
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> result = new LinkedHashMap<String, Object>();
        final Map<String, Object> block = new LinkedHashMap<String, Object>();
        final Map<String, Object> sky = new LinkedHashMap<String, Object>();
        block.put("min", this.getMinBlockLight());
        block.put("max", this.getMaxBlockLight());
        sky.put("min", this.getMinSkyLight());
        sky.put("max", this.getMaxSkyLight());
        result.put("block-light", block);
        result.put("sky-light", sky);
        return result;
    }
    
    @NotNull
    public static SpawnRule deserialize(@NotNull final Map<String, Object> args) {
        int minBlock = 0;
        int maxBlock = 0;
        int minSky = 0;
        int maxSky = 0;
        final Object block = args.get("block-light");
        final Object sky = args.get("sky-light");
        if (block instanceof Map) {
            final Map<?, ?> blockMap = (Map<?, ?>)block;
            if (blockMap.containsKey("min")) {
                minBlock = (int)blockMap.get("min");
            }
            if (blockMap.containsKey("max")) {
                maxBlock = (int)blockMap.get("max");
            }
        }
        if (sky instanceof Map) {
            final Map<?, ?> skyMap = (Map<?, ?>)sky;
            if (skyMap.containsKey("min")) {
                minSky = (int)skyMap.get("min");
            }
            if (skyMap.containsKey("max")) {
                maxSky = (int)skyMap.get("max");
            }
        }
        return new SpawnRule(minBlock, maxBlock, minSky, maxSky);
    }
}
