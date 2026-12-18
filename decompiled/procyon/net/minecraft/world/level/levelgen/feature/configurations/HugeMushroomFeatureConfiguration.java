// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import com.mojang.serialization.Codec;

public class HugeMushroomFeatureConfiguration implements FeatureConfiguration
{
    public static final Codec<HugeMushroomFeatureConfiguration> CODEC;
    public final BlockStateProvider capProvider;
    public final BlockStateProvider stemProvider;
    public final int foliageRadius;
    
    public HugeMushroomFeatureConfiguration(final BlockStateProvider capProvider, final BlockStateProvider stemProvider, final int foliageRadius) {
        this.capProvider = capProvider;
        this.stemProvider = stemProvider;
        this.foliageRadius = foliageRadius;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockStateProvider.CODEC.fieldOf("cap_provider").forGetter(config -> config.capProvider), BlockStateProvider.CODEC.fieldOf("stem_provider").forGetter(config -> config.stemProvider), Codec.INT.fieldOf("foliage_radius").orElse(2).forGetter(config -> config.foliageRadius)).apply(instance, HugeMushroomFeatureConfiguration::new));
    }
}
