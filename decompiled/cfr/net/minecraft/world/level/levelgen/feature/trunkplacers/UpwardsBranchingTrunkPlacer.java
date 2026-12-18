/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.Lists;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

public class UpwardsBranchingTrunkPlacer
extends TrunkPlacer {
    public static final MapCodec<UpwardsBranchingTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> UpwardsBranchingTrunkPlacer.trunkPlacerParts(instance).and(instance.group(((MapCodec)IntProvider.POSITIVE_CODEC.fieldOf("extra_branch_steps")).forGetter(trunkPlacer -> trunkPlacer.extraBranchSteps), ((MapCodec)Codec.floatRange(0.0f, 1.0f).fieldOf("place_branch_per_log_probability")).forGetter(trunkPlacer -> Float.valueOf(trunkPlacer.placeBranchPerLogProbability)), ((MapCodec)IntProvider.NON_NEGATIVE_CODEC.fieldOf("extra_branch_length")).forGetter(trunkPlacer -> trunkPlacer.extraBranchLength), ((MapCodec)RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("can_grow_through")).forGetter(trunkPlacer -> trunkPlacer.canGrowThrough))).apply((Applicative<UpwardsBranchingTrunkPlacer, ?>)instance, UpwardsBranchingTrunkPlacer::new));
    private final IntProvider extraBranchSteps;
    private final float placeBranchPerLogProbability;
    private final IntProvider extraBranchLength;
    private final HolderSet<Block> canGrowThrough;
    private static transient /* synthetic */ String ykebIZeduu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public UpwardsBranchingTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, IntProvider extraBranchSteps, float placeBranchPerLogProbability, IntProvider extraBranchLength, HolderSet<Block> canGrowThrough) {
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
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, int freeTreeHeight, BlockPos pos, TreeConfiguration config) {
        ArrayList<FoliagePlacer.FoliageAttachment> list = Lists.newArrayList();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < freeTreeHeight; ++i) {
            int i1 = pos.getY() + i;
            if (this.placeLog(level, blockSetter, random, mutableBlockPos.set(pos.getX(), i1, pos.getZ()), config) && i < freeTreeHeight - 1 && random.nextFloat() < this.placeBranchPerLogProbability) {
                Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                int i2 = this.extraBranchLength.sample(random);
                int max = Math.max(0, i2 - this.extraBranchLength.sample(random) - 1);
                int i3 = this.extraBranchSteps.sample(random);
                this.placeBranch(level, blockSetter, random, freeTreeHeight, config, list, mutableBlockPos, i1, randomDirection, max, i3);
            }
            if (i != freeTreeHeight - 1) continue;
            list.add(new FoliagePlacer.FoliageAttachment(mutableBlockPos.set(pos.getX(), i1 + 1, pos.getZ()), 0, false));
        }
        return list;
    }

    private void placeBranch(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, int freeTreeHeight, TreeConfiguration treeConfig, List<FoliagePlacer.FoliageAttachment> foliageAttachments, BlockPos.MutableBlockPos pos, int y, Direction direction, int extraBranchLength, int extraBranchSteps) {
        int i = y + extraBranchLength;
        int x = pos.getX();
        int z = pos.getZ();
        for (int i1 = extraBranchLength; i1 < freeTreeHeight && extraBranchSteps > 0; ++i1, --extraBranchSteps) {
            if (i1 < 1) continue;
            int i2 = y + i1;
            i = i2;
            if (this.placeLog(level, blockSetter, random, pos.set(x += direction.getStepX(), i2, z += direction.getStepZ()), treeConfig)) {
                i = i2 + 1;
            }
            foliageAttachments.add(new FoliagePlacer.FoliageAttachment(pos.immutable(), 0, false));
        }
        if (i - y > 1) {
            BlockPos blockPos = new BlockPos(x, i, z);
            foliageAttachments.add(new FoliagePlacer.FoliageAttachment(blockPos, 0, false));
            foliageAttachments.add(new FoliagePlacer.FoliageAttachment(blockPos.below(2), 0, false));
        }
    }

    @Override
    protected boolean validTreePos(LevelSimulatedReader level, BlockPos pos) {
        return super.validTreePos(level, pos) || level.isStateAtPosition(pos, blockState -> blockState.is(this.canGrowThrough));
    }
}

