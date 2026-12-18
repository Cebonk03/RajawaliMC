// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import java.util.function.Function;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.function.BiConsumer;
import net.minecraft.world.level.LevelSimulatedReader;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

public abstract class TrunkPlacer
{
    public static final Codec<TrunkPlacer> CODEC;
    private static final int MAX_BASE_HEIGHT = 32;
    private static final int MAX_RAND = 24;
    public static final int MAX_HEIGHT = 80;
    protected final int baseHeight;
    protected final int heightRandA;
    protected final int heightRandB;
    
    protected static <P extends TrunkPlacer> Products.P3<RecordCodecBuilder.Mu<P>, Integer, Integer, Integer> trunkPlacerParts(final RecordCodecBuilder.Instance<P> instance) {
        return instance.group((App<RecordCodecBuilder.Mu<P>, Integer>)Codec.intRange(0, 32).fieldOf("base_height").forGetter(trunkPlacer -> trunkPlacer.baseHeight), (App<RecordCodecBuilder.Mu<P>, Integer>)Codec.intRange(0, 24).fieldOf("height_rand_a").forGetter(trunkPlacer -> trunkPlacer.heightRandA), (App<RecordCodecBuilder.Mu<P>, Integer>)Codec.intRange(0, 24).fieldOf("height_rand_b").forGetter(trunkPlacer -> trunkPlacer.heightRandB));
    }
    
    public TrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB) {
        this.baseHeight = baseHeight;
        this.heightRandA = heightRandA;
        this.heightRandB = heightRandB;
    }
    
    protected abstract TrunkPlacerType<?> type();
    
    public abstract List<FoliagePlacer.FoliageAttachment> placeTrunk(final LevelSimulatedReader p0, final BiConsumer<BlockPos, BlockState> p1, final RandomSource p2, final int p3, final BlockPos p4, final TreeConfiguration p5);
    
    public int getTreeHeight(final RandomSource random) {
        return this.baseHeight + random.nextInt(this.heightRandA + 1) + random.nextInt(this.heightRandB + 1);
    }
    
    private static boolean isDirt(final LevelSimulatedReader level, final BlockPos pos) {
        return level.isStateAtPosition(pos, state -> Feature.isDirt(state) && !state.is(Blocks.GRASS_BLOCK) && !state.is(Blocks.MYCELIUM));
    }
    
    protected static void setDirtAt(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final BlockPos pos, final TreeConfiguration config) {
        if (config.forceDirt || !isDirt(level, pos)) {
            blockSetter.accept(pos, config.dirtProvider.getState(random, pos));
        }
    }
    
    protected boolean placeLog(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final BlockPos pos, final TreeConfiguration config) {
        return this.placeLog(level, blockSetter, random, pos, config, Function.identity());
    }
    
    protected boolean placeLog(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final BlockPos pos, final TreeConfiguration config, final Function<BlockState, BlockState> propertySetter) {
        if (this.validTreePos(level, pos)) {
            blockSetter.accept(pos, propertySetter.apply(config.trunkProvider.getState(random, pos)));
            return true;
        }
        return false;
    }
    
    protected void placeLogIfFree(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final BlockPos.MutableBlockPos pos, final TreeConfiguration config) {
        if (this.isFree(level, pos)) {
            this.placeLog(level, blockSetter, random, pos, config);
        }
    }
    
    protected boolean validTreePos(final LevelSimulatedReader level, final BlockPos pos) {
        return TreeFeature.validTreePos(level, pos);
    }
    
    public boolean isFree(final LevelSimulatedReader level, final BlockPos pos) {
        return this.validTreePos(level, pos) || level.isStateAtPosition(pos, blockState -> blockState.is(BlockTags.LOGS));
    }
    
    static {
        CODEC = BuiltInRegistries.TRUNK_PLACER_TYPE.byNameCodec().dispatch((Function<? super TrunkPlacer, ? extends TrunkPlacerType<?>>)TrunkPlacer::type, (Function<? super TrunkPlacerType<?>, ? extends MapCodec<? extends TrunkPlacer>>)TrunkPlacerType::codec);
    }
}
