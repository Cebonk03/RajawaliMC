// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.stateproviders;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;

public class SimpleStateProvider extends BlockStateProvider
{
    public static final MapCodec<SimpleStateProvider> CODEC;
    private final BlockState state;
    
    protected SimpleStateProvider(final BlockState state) {
        this.state = state;
    }
    
    @Override
    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.SIMPLE_STATE_PROVIDER;
    }
    
    @Override
    public BlockState getState(final RandomSource random, final BlockPos pos) {
        return this.state;
    }
    
    static {
        CODEC = BlockState.CODEC.fieldOf("state").xmap((Function<? super BlockState, ? extends SimpleStateProvider>)SimpleStateProvider::new, provider -> provider.state);
    }
}
