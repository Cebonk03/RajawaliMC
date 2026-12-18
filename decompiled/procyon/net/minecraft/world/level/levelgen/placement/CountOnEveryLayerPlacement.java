// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

@Deprecated
public class CountOnEveryLayerPlacement extends PlacementModifier
{
    public static final MapCodec<CountOnEveryLayerPlacement> CODEC;
    private final IntProvider count;
    
    private CountOnEveryLayerPlacement(final IntProvider count) {
        this.count = count;
    }
    
    public static CountOnEveryLayerPlacement of(final IntProvider count) {
        return new CountOnEveryLayerPlacement(count);
    }
    
    public static CountOnEveryLayerPlacement of(final int count) {
        return of(ConstantInt.of(count));
    }
    
    @Override
    public Stream<BlockPos> getPositions(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        final Stream.Builder<BlockPos> builder = Stream.builder();
        int i = 0;
        boolean flag;
        do {
            flag = false;
            for (int i2 = 0; i2 < this.count.sample(random); ++i2) {
                final int i3 = random.nextInt(16) + pos.getX();
                final int i4 = random.nextInt(16) + pos.getZ();
                final int height = context.getHeight(Heightmap.Types.MOTION_BLOCKING, i3, i4);
                final int i5 = findOnGroundYPosition(context, i3, height, i4, i);
                if (i5 != Integer.MAX_VALUE) {
                    builder.add(new BlockPos(i3, i5, i4));
                    flag = true;
                }
            }
            ++i;
        } while (flag);
        return builder.build();
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.COUNT_ON_EVERY_LAYER;
    }
    
    private static int findOnGroundYPosition(final PlacementContext context, final int x, final int y, final int z, final int count) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(x, y, z);
        int i = 0;
        BlockState blockState = context.getBlockState(mutableBlockPos);
        for (int i2 = y; i2 >= context.getMinY() + 1; --i2) {
            mutableBlockPos.setY(i2 - 1);
            final BlockState blockState2 = context.getBlockState(mutableBlockPos);
            if (!isEmpty(blockState2) && isEmpty(blockState) && !blockState2.is(Blocks.BEDROCK)) {
                if (i == count) {
                    return mutableBlockPos.getY() + 1;
                }
                ++i;
            }
            blockState = blockState2;
        }
        return Integer.MAX_VALUE;
    }
    
    private static boolean isEmpty(final BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) || state.is(Blocks.LAVA);
    }
    
    static {
        CODEC = IntProvider.codec(0, 256).fieldOf("count").xmap((Function<? super IntProvider, ? extends CountOnEveryLayerPlacement>)CountOnEveryLayerPlacement::new, placement -> placement.count);
    }
}
