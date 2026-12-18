// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.treedecorators;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.feature.Feature;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import com.mojang.serialization.MapCodec;

public class AlterGroundDecorator extends TreeDecorator
{
    public static final MapCodec<AlterGroundDecorator> CODEC;
    private final BlockStateProvider provider;
    
    public AlterGroundDecorator(final BlockStateProvider provider) {
        this.provider = provider;
    }
    
    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.ALTER_GROUND;
    }
    
    @Override
    public void place(final Context context) {
        final List<BlockPos> lowestTrunkOrRootOfTree = TreeFeature.getLowestTrunkOrRootOfTree(context);
        if (!lowestTrunkOrRootOfTree.isEmpty()) {
            final int y = lowestTrunkOrRootOfTree.get(0).getY();
            lowestTrunkOrRootOfTree.stream().filter(pos -> pos.getY() == y).forEach(blockPos -> {
                this.placeCircle(context, blockPos.west().north());
                this.placeCircle(context, blockPos.east(2).north());
                this.placeCircle(context, blockPos.west().south(2));
                this.placeCircle(context, blockPos.east(2).south(2));
                for (int i = 0; i < 5; ++i) {
                    final int randomInt = context.random().nextInt(64);
                    final int i2 = randomInt % 8;
                    final int i3 = randomInt / 8;
                    if (i2 == 0 || i2 == 7 || i3 == 0 || i3 == 7) {
                        this.placeCircle(context, blockPos.offset(-3 + i2, 0, -3 + i3));
                    }
                }
            });
        }
    }
    
    private void placeCircle(final Context context, final BlockPos pos) {
        for (int i = -2; i <= 2; ++i) {
            for (int i2 = -2; i2 <= 2; ++i2) {
                if (Math.abs(i) != 2 || Math.abs(i2) != 2) {
                    this.placeBlockAt(context, pos.offset(i, 0, i2));
                }
            }
        }
    }
    
    private void placeBlockAt(final Context context, final BlockPos pos) {
        for (int i = 2; i >= -3; --i) {
            final BlockPos blockPos = pos.above(i);
            if (Feature.isGrassOrDirt(context.level(), blockPos)) {
                context.setBlock(blockPos, this.provider.getState(context.random(), pos));
                break;
            }
            if (!context.isAir(blockPos) && i < 0) {
                break;
            }
        }
    }
    
    static {
        CODEC = BlockStateProvider.CODEC.fieldOf("provider").xmap((Function<? super BlockStateProvider, ? extends AlterGroundDecorator>)AlterGroundDecorator::new, decorator -> decorator.provider);
    }
}
