// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.rootplacers;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.function.BiConsumer;
import net.minecraft.world.level.LevelSimulatedReader;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.Codec;

public abstract class RootPlacer
{
    public static final Codec<RootPlacer> CODEC;
    protected final IntProvider trunkOffsetY;
    protected final BlockStateProvider rootProvider;
    protected final Optional<AboveRootPlacement> aboveRootPlacement;
    
    protected static <P extends RootPlacer> Products.P3<RecordCodecBuilder.Mu<P>, IntProvider, BlockStateProvider, Optional<AboveRootPlacement>> rootPlacerParts(final RecordCodecBuilder.Instance<P> instance) {
        return instance.group((App<RecordCodecBuilder.Mu<P>, IntProvider>)IntProvider.CODEC.fieldOf("trunk_offset_y").forGetter(placement -> placement.trunkOffsetY), (App<RecordCodecBuilder.Mu<P>, BlockStateProvider>)BlockStateProvider.CODEC.fieldOf("root_provider").forGetter(placement -> placement.rootProvider), (App<RecordCodecBuilder.Mu<P>, Optional<AboveRootPlacement>>)AboveRootPlacement.CODEC.optionalFieldOf("above_root_placement").forGetter(placement -> placement.aboveRootPlacement));
    }
    
    public RootPlacer(final IntProvider trunkOffsetY, final BlockStateProvider rootProvider, final Optional<AboveRootPlacement> aboveRootPlacement) {
        this.trunkOffsetY = trunkOffsetY;
        this.rootProvider = rootProvider;
        this.aboveRootPlacement = aboveRootPlacement;
    }
    
    protected abstract RootPlacerType<?> type();
    
    public abstract boolean placeRoots(final LevelSimulatedReader p0, final BiConsumer<BlockPos, BlockState> p1, final RandomSource p2, final BlockPos p3, final BlockPos p4, final TreeConfiguration p5);
    
    protected boolean canPlaceRoot(final LevelSimulatedReader level, final BlockPos pos) {
        return TreeFeature.validTreePos(level, pos);
    }
    
    protected void placeRoot(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final BlockPos pos, final TreeConfiguration treeConfig) {
        if (this.canPlaceRoot(level, pos)) {
            blockSetter.accept(pos, this.getPotentiallyWaterloggedState(level, pos, this.rootProvider.getState(random, pos)));
            if (this.aboveRootPlacement.isPresent()) {
                final AboveRootPlacement aboveRootPlacement = this.aboveRootPlacement.get();
                final BlockPos blockPos = pos.above();
                if (random.nextFloat() < aboveRootPlacement.aboveRootPlacementChance() && level.isStateAtPosition(blockPos, BlockBehaviour.BlockStateBase::isAir)) {
                    blockSetter.accept(blockPos, this.getPotentiallyWaterloggedState(level, blockPos, aboveRootPlacement.aboveRootProvider().getState(random, blockPos)));
                }
            }
        }
    }
    
    protected BlockState getPotentiallyWaterloggedState(final LevelSimulatedReader level, final BlockPos pos, final BlockState state) {
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            final boolean isFluidAtPosition = level.isFluidAtPosition(pos, fluidState -> fluidState.is(FluidTags.WATER));
            return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, isFluidAtPosition);
        }
        return state;
    }
    
    public BlockPos getTrunkOrigin(final BlockPos pos, final RandomSource random) {
        return pos.above(this.trunkOffsetY.sample(random));
    }
    
    static {
        CODEC = BuiltInRegistries.ROOT_PLACER_TYPE.byNameCodec().dispatch((Function<? super RootPlacer, ? extends RootPlacerType<?>>)RootPlacer::type, (Function<? super RootPlacerType<?>, ? extends MapCodec<? extends RootPlacer>>)RootPlacerType::codec);
    }
}
