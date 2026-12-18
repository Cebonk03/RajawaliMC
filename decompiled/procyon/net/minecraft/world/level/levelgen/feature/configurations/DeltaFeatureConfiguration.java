// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.Codec;

public class DeltaFeatureConfiguration implements FeatureConfiguration
{
    public static final Codec<DeltaFeatureConfiguration> CODEC;
    private final BlockState contents;
    private final BlockState rim;
    private final IntProvider size;
    private final IntProvider rimSize;
    
    public DeltaFeatureConfiguration(final BlockState contents, final BlockState rim, final IntProvider size, final IntProvider rimSize) {
        this.contents = contents;
        this.rim = rim;
        this.size = size;
        this.rimSize = rimSize;
    }
    
    public BlockState contents() {
        return this.contents;
    }
    
    public BlockState rim() {
        return this.rim;
    }
    
    public IntProvider size() {
        return this.size;
    }
    
    public IntProvider rimSize() {
        return this.rimSize;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockState.CODEC.fieldOf("contents").forGetter(config -> config.contents), BlockState.CODEC.fieldOf("rim").forGetter(config -> config.rim), IntProvider.codec(0, 16).fieldOf("size").forGetter(config -> config.size), IntProvider.codec(0, 16).fieldOf("rim_size").forGetter(config -> config.rimSize)).apply(instance, DeltaFeatureConfiguration::new));
    }
}
