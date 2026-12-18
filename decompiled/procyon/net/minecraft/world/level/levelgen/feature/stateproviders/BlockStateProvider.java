// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.Codec;

public abstract class BlockStateProvider
{
    public static final Codec<BlockStateProvider> CODEC;
    
    public static SimpleStateProvider simple(final BlockState state) {
        return new SimpleStateProvider(state);
    }
    
    public static SimpleStateProvider simple(final Block block) {
        return new SimpleStateProvider(block.defaultBlockState());
    }
    
    protected abstract BlockStateProviderType<?> type();
    
    public abstract BlockState getState(final RandomSource p0, final BlockPos p1);
    
    static {
        CODEC = BuiltInRegistries.BLOCKSTATE_PROVIDER_TYPE.byNameCodec().dispatch((Function<? super BlockStateProvider, ? extends BlockStateProviderType<?>>)BlockStateProvider::type, (Function<? super BlockStateProviderType<?>, ? extends MapCodec<? extends BlockStateProvider>>)BlockStateProviderType::codec);
    }
}
