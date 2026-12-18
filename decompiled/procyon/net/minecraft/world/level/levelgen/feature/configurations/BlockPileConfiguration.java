// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import com.mojang.serialization.Codec;

public class BlockPileConfiguration implements FeatureConfiguration
{
    public static final Codec<BlockPileConfiguration> CODEC;
    public final BlockStateProvider stateProvider;
    
    public BlockPileConfiguration(final BlockStateProvider stateProvider) {
        this.stateProvider = stateProvider;
    }
    
    static {
        CODEC = BlockStateProvider.CODEC.fieldOf("state_provider").xmap((Function<? super BlockStateProvider, ? extends BlockPileConfiguration>)BlockPileConfiguration::new, config -> config.stateProvider).codec();
    }
}
