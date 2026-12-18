// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import com.google.common.collect.ImmutableList;
import java.util.List;
import com.mojang.serialization.Codec;

public class DataPackConfig
{
    public static final DataPackConfig DEFAULT;
    public static final Codec<DataPackConfig> CODEC;
    private final List<String> enabled;
    private final List<String> disabled;
    
    public DataPackConfig(final List<String> enabled, final List<String> disabled) {
        this.enabled = (List<String>)ImmutableList.copyOf((Collection<?>)enabled);
        this.disabled = (List<String>)ImmutableList.copyOf((Collection<?>)disabled);
    }
    
    public List<String> getEnabled() {
        return this.enabled;
    }
    
    public List<String> getDisabled() {
        return this.disabled;
    }
    
    static {
        DEFAULT = new DataPackConfig(ImmutableList.of("vanilla"), (List<String>)ImmutableList.of());
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.listOf().fieldOf("Enabled").forGetter(getter -> getter.enabled), Codec.STRING.listOf().fieldOf("Disabled").forGetter(getter -> getter.disabled)).apply(instance, DataPackConfig::new));
    }
}
