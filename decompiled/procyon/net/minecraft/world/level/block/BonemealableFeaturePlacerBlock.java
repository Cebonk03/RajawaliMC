// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.MapCodec;

public class BonemealableFeaturePlacerBlock extends Block implements BonemealableBlock
{
    public static final MapCodec<BonemealableFeaturePlacerBlock> CODEC;
    private final ResourceKey<ConfiguredFeature<?, ?>> feature;
    
    public MapCodec<BonemealableFeaturePlacerBlock> codec() {
        return BonemealableFeaturePlacerBlock.CODEC;
    }
    
    public BonemealableFeaturePlacerBlock(final ResourceKey<ConfiguredFeature<?, ?>> feature, final Properties properties) {
        super(properties);
        this.feature = feature;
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
        level.registryAccess().lookup((ResourceKey<? extends Registry<?>>)Registries.CONFIGURED_FEATURE).flatMap(registry -> registry.get(this.feature)).ifPresent(reference -> reference.value().place(level, level.getChunkSource().getGenerator(), random, pos.above()));
    }
    
    @Override
    public Type getType() {
        return Type.NEIGHBOR_SPREADER;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.CONFIGURED_FEATURE).fieldOf("feature").forGetter(block -> block.feature), BlockBehaviour.propertiesCodec()).apply(instance, BonemealableFeaturePlacerBlock::new));
    }
}
