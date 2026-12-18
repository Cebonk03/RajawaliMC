// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.RandomSource;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import com.mojang.serialization.MapCodec;

public class PlaceOnGroundDecorator extends TreeDecorator
{
    public static final MapCodec<PlaceOnGroundDecorator> CODEC;
    private final int tries;
    private final int radius;
    private final int height;
    private final BlockStateProvider blockStateProvider;
    
    public PlaceOnGroundDecorator(final int tries, final int radius, final int height, final BlockStateProvider blockStateProvider) {
        this.tries = tries;
        this.radius = radius;
        this.height = height;
        this.blockStateProvider = blockStateProvider;
    }
    
    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.PLACE_ON_GROUND;
    }
    
    @Override
    public void place(final Context context) {
        final List<BlockPos> lowestTrunkOrRootOfTree = TreeFeature.getLowestTrunkOrRootOfTree(context);
        if (!lowestTrunkOrRootOfTree.isEmpty()) {
            final BlockPos blockPos = lowestTrunkOrRootOfTree.getFirst();
            final int y = blockPos.getY();
            int x = blockPos.getX();
            int x2 = blockPos.getX();
            int z = blockPos.getZ();
            int z2 = blockPos.getZ();
            for (final BlockPos blockPos2 : lowestTrunkOrRootOfTree) {
                if (blockPos2.getY() == y) {
                    x = Math.min(x, blockPos2.getX());
                    x2 = Math.max(x2, blockPos2.getX());
                    z = Math.min(z, blockPos2.getZ());
                    z2 = Math.max(z2, blockPos2.getZ());
                }
            }
            final RandomSource randomSource = context.random();
            final BoundingBox boundingBox = new BoundingBox(x, y, z, x2, y, z2).inflatedBy(this.radius, this.height, this.radius);
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i = 0; i < this.tries; ++i) {
                mutableBlockPos.set(randomSource.nextIntBetweenInclusive(boundingBox.minX(), boundingBox.maxX()), randomSource.nextIntBetweenInclusive(boundingBox.minY(), boundingBox.maxY()), randomSource.nextIntBetweenInclusive(boundingBox.minZ(), boundingBox.maxZ()));
                this.attemptToPlaceBlockAbove(context, mutableBlockPos);
            }
        }
    }
    
    private void attemptToPlaceBlockAbove(final Context context, final BlockPos pos) {
        final BlockPos blockPos = pos.above();
        if (context.level().isStateAtPosition(blockPos, blockState -> blockState.isAir() || blockState.is(Blocks.VINE)) && context.checkBlock(pos, BlockBehaviour.BlockStateBase::isSolidRender) && context.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos).getY() <= blockPos.getY()) {
            context.setBlock(blockPos, this.blockStateProvider.getState(context.random(), blockPos));
        }
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.POSITIVE_INT.fieldOf("tries").orElse(128).forGetter(decorator -> decorator.tries), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("radius").orElse(2).forGetter(decorator -> decorator.radius), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("height").orElse(1).forGetter(decorator -> decorator.height), BlockStateProvider.CODEC.fieldOf("block_state_provider").forGetter(decorator -> decorator.blockStateProvider)).apply(instance, PlaceOnGroundDecorator::new));
    }
}
