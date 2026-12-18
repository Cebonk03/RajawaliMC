// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class GrassBlock extends SpreadingSnowyDirtBlock implements BonemealableBlock
{
    public static final MapCodec<GrassBlock> CODEC;
    
    public MapCodec<GrassBlock> codec() {
        return GrassBlock.CODEC;
    }
    
    public GrassBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return level.getBlockState(pos.above()).isAir();
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final BlockPos blockPos = pos.above();
        final BlockState blockState = Blocks.SHORT_GRASS.defaultBlockState();
        final Optional<Holder.Reference<PlacedFeature>> optional = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.PLACED_FEATURE).get(VegetationPlacements.GRASS_BONEMEAL);
        int i = 0;
    Label_0359_Outer:
        while (i < 128) {
            BlockPos blockPos2 = blockPos;
            int i2 = 0;
            while (true) {
                while (i2 < i / 16) {
                    blockPos2 = blockPos2.offset(random.nextInt(3) - 1, (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                    if (level.getBlockState(blockPos2.below()).is(this)) {
                        if (!level.getBlockState(blockPos2).isCollisionShapeFullBlock(level, blockPos2)) {
                            ++i2;
                            continue Label_0359_Outer;
                        }
                    }
                    ++i;
                    continue Label_0359_Outer;
                }
                final BlockState blockState2 = level.getBlockState(blockPos2);
                if (blockState2.is(blockState.getBlock()) && random.nextInt(10) == 0) {
                    final BonemealableBlock bonemealableBlock = (BonemealableBlock)blockState.getBlock();
                    if (bonemealableBlock.isValidBonemealTarget(level, blockPos2, blockState2)) {
                        bonemealableBlock.performBonemeal(level, random, blockPos2, blockState2);
                    }
                }
                if (blockState2.isAir()) {
                    Holder<PlacedFeature> holder;
                    if (random.nextInt(8) == 0) {
                        final List<ConfiguredFeature<?, ?>> flowerFeatures = level.getBiome(blockPos2).value().getGenerationSettings().getFlowerFeatures();
                        if (flowerFeatures.isEmpty()) {
                            continue;
                        }
                        final int randomInt = random.nextInt(flowerFeatures.size());
                        holder = ((RandomPatchConfiguration)flowerFeatures.get(randomInt).config()).feature();
                    }
                    else {
                        if (!optional.isPresent()) {
                            continue;
                        }
                        holder = optional.get();
                    }
                    holder.value().place(level, level.getChunkSource().getGenerator(), random, blockPos2);
                }
                continue;
            }
        }
    }
    
    @Override
    public Type getType() {
        return Type.NEIGHBOR_SPREADER;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(GrassBlock::new);
    }
}
