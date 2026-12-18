// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.treedecorators;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Util;
import net.minecraft.world.level.WorldGenLevel;
import com.mojang.serialization.MapCodec;

public class PaleMossDecorator extends TreeDecorator
{
    public static final MapCodec<PaleMossDecorator> CODEC;
    private final float leavesProbability;
    private final float trunkProbability;
    private final float groundProbability;
    
    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.PALE_MOSS;
    }
    
    public PaleMossDecorator(final float leavesProbability, final float trunkProbability, final float groundProbability) {
        this.leavesProbability = leavesProbability;
        this.trunkProbability = trunkProbability;
        this.groundProbability = groundProbability;
    }
    
    @Override
    public void place(final Context context) {
        final RandomSource randomSource = context.random();
        final WorldGenLevel worldGenLevel = (WorldGenLevel)context.level();
        final List<BlockPos> list = Util.shuffledCopy(context.logs(), randomSource);
        if (!list.isEmpty()) {
            final BlockPos blockPos = Collections.min((Collection<? extends BlockPos>)list, Comparator.comparingInt(Vec3i::getY));
            if (randomSource.nextFloat() < this.groundProbability) {
                worldGenLevel.registryAccess().lookup((ResourceKey<? extends Registry<?>>)Registries.CONFIGURED_FEATURE).flatMap(registry -> registry.get(VegetationFeatures.PALE_MOSS_PATCH)).ifPresent(reference -> reference.value().place(worldGenLevel, worldGenLevel.getLevel().getChunkSource().getGenerator(), randomSource, blockPos.above()));
            }
            context.logs().forEach(pos -> {
                if (randomSource.nextFloat() < this.trunkProbability) {
                    final BlockPos blockPos2 = pos.below();
                    if (context.isAir(blockPos2)) {
                        addMossHanger(blockPos2, context);
                    }
                }
                return;
            });
            context.leaves().forEach(pos -> {
                if (randomSource.nextFloat() < this.leavesProbability) {
                    final BlockPos blockPos3 = pos.below();
                    if (context.isAir(blockPos3)) {
                        addMossHanger(blockPos3, context);
                    }
                }
            });
        }
    }
    
    private static void addMossHanger(BlockPos pos, final Context context) {
        while (context.isAir(pos.below()) && context.random().nextFloat() >= 0.5) {
            context.setBlock(pos, ((StateHolder<O, BlockState>)Blocks.PALE_HANGING_MOSS.defaultBlockState()).setValue((Property<Comparable>)HangingMossBlock.TIP, false));
            pos = pos.below();
        }
        context.setBlock(pos, ((StateHolder<O, BlockState>)Blocks.PALE_HANGING_MOSS.defaultBlockState()).setValue((Property<Comparable>)HangingMossBlock.TIP, true));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.floatRange(0.0f, 1.0f).fieldOf("leaves_probability").forGetter(decorator -> decorator.leavesProbability), Codec.floatRange(0.0f, 1.0f).fieldOf("trunk_probability").forGetter(decorator -> decorator.trunkProbability), Codec.floatRange(0.0f, 1.0f).fieldOf("ground_probability").forGetter(decorator -> decorator.groundProbability)).apply(instance, PaleMossDecorator::new));
    }
}
