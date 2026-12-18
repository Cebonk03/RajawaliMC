// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import com.google.common.collect.Lists;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.function.BiConsumer;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

public class UpwardsBranchingTrunkPlacer extends TrunkPlacer
{
    public static final MapCodec<UpwardsBranchingTrunkPlacer> CODEC;
    private final IntProvider extraBranchSteps;
    private final float placeBranchPerLogProbability;
    private final IntProvider extraBranchLength;
    private final HolderSet<Block> canGrowThrough;
    
    public UpwardsBranchingTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB, final IntProvider extraBranchSteps, final float placeBranchPerLogProbability, final IntProvider extraBranchLength, final HolderSet<Block> canGrowThrough) {
        super(baseHeight, heightRandA, heightRandB);
        this.extraBranchSteps = extraBranchSteps;
        this.placeBranchPerLogProbability = placeBranchPerLogProbability;
        this.extraBranchLength = extraBranchLength;
        this.canGrowThrough = canGrowThrough;
    }
    
    @Override
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.UPWARDS_BRANCHING_TRUNK_PLACER;
    }
    
    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final int freeTreeHeight, final BlockPos pos, final TreeConfiguration config) {
        final List<FoliagePlacer.FoliageAttachment> list = (List<FoliagePlacer.FoliageAttachment>)Lists.newArrayList();
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < freeTreeHeight; ++i) {
            final int i2 = pos.getY() + i;
            if (this.placeLog(level, blockSetter, random, mutableBlockPos.set(pos.getX(), i2, pos.getZ()), config) && i < freeTreeHeight - 1 && random.nextFloat() < this.placeBranchPerLogProbability) {
                final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                final int i3 = this.extraBranchLength.sample(random);
                final int max = Math.max(0, i3 - this.extraBranchLength.sample(random) - 1);
                final int i4 = this.extraBranchSteps.sample(random);
                this.placeBranch(level, blockSetter, random, freeTreeHeight, config, list, mutableBlockPos, i2, randomDirection, max, i4);
            }
            if (i == freeTreeHeight - 1) {
                list.add(new FoliagePlacer.FoliageAttachment(mutableBlockPos.set(pos.getX(), i2 + 1, pos.getZ()), 0, false));
            }
        }
        return list;
    }
    
    private void placeBranch(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final int freeTreeHeight, final TreeConfiguration treeConfig, final List<FoliagePlacer.FoliageAttachment> foliageAttachments, final BlockPos.MutableBlockPos pos, final int y, final Direction direction, final int extraBranchLength, int extraBranchSteps) {
        int i = y + extraBranchLength;
        int x = pos.getX();
        int z = pos.getZ();
        for (int i2 = extraBranchLength; i2 < freeTreeHeight && extraBranchSteps > 0; ++i2, --extraBranchSteps) {
            if (i2 >= 1) {
                final int i3 = y + i2;
                x += direction.getStepX();
                z += direction.getStepZ();
                i = i3;
                if (this.placeLog(level, blockSetter, random, pos.set(x, i3, z), treeConfig)) {
                    i = i3 + 1;
                }
                foliageAttachments.add(new FoliagePlacer.FoliageAttachment(pos.immutable(), 0, false));
            }
        }
        if (i - y > 1) {
            final BlockPos blockPos = new BlockPos(x, i, z);
            foliageAttachments.add(new FoliagePlacer.FoliageAttachment(blockPos, 0, false));
            foliageAttachments.add(new FoliagePlacer.FoliageAttachment(blockPos.below(2), 0, false));
        }
    }
    
    @Override
    protected boolean validTreePos(final LevelSimulatedReader level, final BlockPos pos) {
        return super.validTreePos(level, pos) || level.isStateAtPosition(pos, blockState -> blockState.is(this.canGrowThrough));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> TrunkPlacer.trunkPlacerParts((RecordCodecBuilder.Instance<TrunkPlacer>)instance).and((Products.P4<RecordCodecBuilder.Mu<TrunkPlacer>, IntProvider, Float, IntProvider, HolderSet>)instance.group(IntProvider.POSITIVE_CODEC.fieldOf("extra_branch_steps").forGetter(trunkPlacer -> trunkPlacer.extraBranchSteps), Codec.floatRange(0.0f, 1.0f).fieldOf("place_branch_per_log_probability").forGetter(trunkPlacer -> trunkPlacer.placeBranchPerLogProbability), IntProvider.NON_NEGATIVE_CODEC.fieldOf("extra_branch_length").forGetter(trunkPlacer -> trunkPlacer.extraBranchLength), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("can_grow_through").forGetter(trunkPlacer -> trunkPlacer.canGrowThrough))).apply(instance, UpwardsBranchingTrunkPlacer::new));
    }
}
