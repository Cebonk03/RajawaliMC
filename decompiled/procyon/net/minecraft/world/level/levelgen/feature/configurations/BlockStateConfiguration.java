// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.Codec;

public class BlockStateConfiguration implements FeatureConfiguration
{
    public static final Codec<BlockStateConfiguration> CODEC;
    public final BlockState state;
    
    public BlockStateConfiguration(final BlockState state) {
        this.state = state;
    }
    
    static {
        CODEC = BlockState.CODEC.fieldOf("state").xmap((Function<? super BlockState, ? extends BlockStateConfiguration>)BlockStateConfiguration::new, config -> config.state).codec();
    }
}
