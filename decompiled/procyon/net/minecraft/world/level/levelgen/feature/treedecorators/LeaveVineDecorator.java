// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.treedecorators;

import java.util.function.Function;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.VineBlock;
import com.mojang.serialization.MapCodec;

public class LeaveVineDecorator extends TreeDecorator
{
    public static final MapCodec<LeaveVineDecorator> CODEC;
    private final float probability;
    
    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.LEAVE_VINE;
    }
    
    public LeaveVineDecorator(final float probability) {
        this.probability = probability;
    }
    
    @Override
    public void place(final Context context) {
        final RandomSource randomSource = context.random();
        context.leaves().forEach(blockPos -> {
            if (randomSource.nextFloat() < this.probability) {
                final BlockPos blockPos2 = blockPos.west();
                if (context.isAir(blockPos2)) {
                    addHangingVine(blockPos2, VineBlock.EAST, context);
                }
            }
            if (randomSource.nextFloat() < this.probability) {
                final BlockPos blockPos3 = blockPos.east();
                if (context.isAir(blockPos3)) {
                    addHangingVine(blockPos3, VineBlock.WEST, context);
                }
            }
            if (randomSource.nextFloat() < this.probability) {
                final BlockPos blockPos4 = blockPos.north();
                if (context.isAir(blockPos4)) {
                    addHangingVine(blockPos4, VineBlock.SOUTH, context);
                }
            }
            if (randomSource.nextFloat() < this.probability) {
                final BlockPos blockPos5 = blockPos.south();
                if (context.isAir(blockPos5)) {
                    addHangingVine(blockPos5, VineBlock.NORTH, context);
                }
            }
        });
    }
    
    private static void addHangingVine(final BlockPos pos, final BooleanProperty sideProperty, final Context context) {
        context.placeVine(pos, sideProperty);
        int i = 4;
        for (BlockPos var4 = pos.below(); context.isAir(var4) && i > 0; var4 = var4.below(), --i) {
            context.placeVine(var4, sideProperty);
        }
    }
    
    static {
        CODEC = Codec.floatRange(0.0f, 1.0f).fieldOf("probability").xmap((Function<? super Float, ? extends LeaveVineDecorator>)LeaveVineDecorator::new, decorator -> decorator.probability);
    }
}
