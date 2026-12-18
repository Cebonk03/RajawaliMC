// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.stateproviders;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.DataResult;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.random.WeightedList;
import com.mojang.serialization.MapCodec;

public class WeightedStateProvider extends BlockStateProvider
{
    public static final MapCodec<WeightedStateProvider> CODEC;
    private final WeightedList<BlockState> weightedList;
    
    private static DataResult<WeightedStateProvider> create(final WeightedList<BlockState> weightedList) {
        return weightedList.isEmpty() ? DataResult.error(() -> "WeightedStateProvider with no states") : DataResult.success(new WeightedStateProvider(weightedList));
    }
    
    public WeightedStateProvider(final WeightedList<BlockState> weightedList) {
        this.weightedList = weightedList;
    }
    
    public WeightedStateProvider(final WeightedList.Builder<BlockState> weightedList) {
        this(weightedList.build());
    }
    
    @Override
    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.WEIGHTED_STATE_PROVIDER;
    }
    
    @Override
    public BlockState getState(final RandomSource random, final BlockPos pos) {
        return this.weightedList.getRandomOrThrow(random);
    }
    
    static {
        CODEC = WeightedList.nonEmptyCodec(BlockState.CODEC).comapFlatMap((Function<? super WeightedList<BlockState>, ? extends DataResult<? extends WeightedStateProvider>>)WeightedStateProvider::create, provider -> provider.weightedList).fieldOf("entries");
    }
}
