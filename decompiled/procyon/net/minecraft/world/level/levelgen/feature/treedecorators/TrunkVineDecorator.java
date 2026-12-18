// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.treedecorators;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.VineBlock;
import com.mojang.serialization.MapCodec;

public class TrunkVineDecorator extends TreeDecorator
{
    public static final MapCodec<TrunkVineDecorator> CODEC;
    public static final TrunkVineDecorator INSTANCE;
    
    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.TRUNK_VINE;
    }
    
    @Override
    public void place(final Context context) {
        final RandomSource randomSource = context.random();
        context.logs().forEach(blockPos -> {
            if (randomSource.nextInt(3) > 0) {
                final BlockPos blockPos2 = blockPos.west();
                if (context.isAir(blockPos2)) {
                    context.placeVine(blockPos2, VineBlock.EAST);
                }
            }
            if (randomSource.nextInt(3) > 0) {
                final BlockPos blockPos3 = blockPos.east();
                if (context.isAir(blockPos3)) {
                    context.placeVine(blockPos3, VineBlock.WEST);
                }
            }
            if (randomSource.nextInt(3) > 0) {
                final BlockPos blockPos4 = blockPos.north();
                if (context.isAir(blockPos4)) {
                    context.placeVine(blockPos4, VineBlock.SOUTH);
                }
            }
            if (randomSource.nextInt(3) > 0) {
                final BlockPos blockPos5 = blockPos.south();
                if (context.isAir(blockPos5)) {
                    context.placeVine(blockPos5, VineBlock.NORTH);
                }
            }
        });
    }
    
    static {
        CODEC = MapCodec.unit(() -> TrunkVineDecorator.INSTANCE);
        INSTANCE = new TrunkVineDecorator();
    }
}
