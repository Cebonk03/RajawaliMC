// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.world.worldgen;

import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.KeyDispatchDataCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.resources.Identifier;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import net.minecraft.world.level.levelgen.SurfaceRules;

@DefaultQualifier(NonNull.class)
record OptionallyFlatBedrockConditionSource(Identifier randomName, VerticalAnchor trueAtAndBelow, VerticalAnchor falseAtAndAbove, boolean isRoof) implements SurfaceRules.ConditionSource {
    private static final ResourceKey<MapCodec<? extends SurfaceRules.ConditionSource>> CODEC_RESOURCE_KEY;
    private static final KeyDispatchDataCodec<OptionallyFlatBedrockConditionSource> CODEC;
    
    public static void bootstrap() {
        Registry.register(BuiltInRegistries.MATERIAL_CONDITION, OptionallyFlatBedrockConditionSource.CODEC_RESOURCE_KEY, OptionallyFlatBedrockConditionSource.CODEC.codec());
    }
    
    @Override
    public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
        return OptionallyFlatBedrockConditionSource.CODEC;
    }
    
    @Override
    public SurfaceRules.Condition apply(final SurfaceRules.Context context) {
        final boolean hasFlatBedrock = context.context.level().paperConfig().environment.generateFlatBedrock;
        final int tempTrueAtAndBelowY = this.trueAtAndBelow().resolveY(context.context);
        final int tempFalseAtAndAboveY = this.falseAtAndAbove().resolveY(context.context);
        final int flatYLevel = this.isRoof ? (Math.max(tempFalseAtAndAboveY, tempTrueAtAndBelowY) - 1) : Math.min(tempFalseAtAndAboveY, tempTrueAtAndBelowY);
        final int trueAtAndBelowY = hasFlatBedrock ? flatYLevel : tempTrueAtAndBelowY;
        final int falseAtAndAboveY = hasFlatBedrock ? flatYLevel : tempFalseAtAndAboveY;
        final PositionalRandomFactory positionalRandomFactory = context.randomState.getOrCreateRandomFactory(this.randomName());
        class VerticalGradientCondition extends SurfaceRules.LazyYCondition
        {
            final /* synthetic */ PositionalRandomFactory val$positionalRandomFactory;
            
            VerticalGradientCondition(final OptionallyFlatBedrockConditionSource this$0, final SurfaceRules.Context context, final SurfaceRules.Context val$positionalRandomFactory) {
                this.val$positionalRandomFactory = (PositionalRandomFactory)val$positionalRandomFactory;
                super(context);
            }
            
            @Override
            protected boolean compute() {
                final int blockY = ((LazyCondition)this).context.blockY;
                if (blockY <= trueAtAndBelowY) {
                    return true;
                }
                if (blockY >= falseAtAndAboveY) {
                    return false;
                }
                final double d = Mth.map(blockY, trueAtAndBelowY, falseAtAndAboveY, 1.0, 0.0);
                final RandomSource randomSource = this.val$positionalRandomFactory.at(((LazyCondition)this).context.blockX, blockY, ((LazyCondition)this).context.blockZ);
                return randomSource.nextFloat() < d;
            }
        }
        return new VerticalGradientCondition(this, context);
    }
    
    static {
        CODEC_RESOURCE_KEY = ResourceKey.create((ResourceKey<? extends Registry<MapCodec<? extends SurfaceRules.ConditionSource>>>)Registries.MATERIAL_CONDITION, Identifier.fromNamespaceAndPath("paper", "optionally_flat_bedrock_condition_source"));
        CODEC = KeyDispatchDataCodec.of((MapCodec<OptionallyFlatBedrockConditionSource>)RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("random_name").forGetter(OptionallyFlatBedrockConditionSource::randomName), VerticalAnchor.CODEC.fieldOf("true_at_and_below").forGetter(OptionallyFlatBedrockConditionSource::trueAtAndBelow), VerticalAnchor.CODEC.fieldOf("false_at_and_above").forGetter(OptionallyFlatBedrockConditionSource::falseAtAndAbove), Codec.BOOL.fieldOf("is_roof").forGetter(OptionallyFlatBedrockConditionSource::isRoof)).apply(instance, OptionallyFlatBedrockConditionSource::new)));
    }
}
