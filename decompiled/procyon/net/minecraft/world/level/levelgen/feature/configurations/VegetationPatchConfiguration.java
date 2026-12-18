// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function10;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;
import com.mojang.serialization.Codec;

public class VegetationPatchConfiguration implements FeatureConfiguration
{
    public static final Codec<VegetationPatchConfiguration> CODEC;
    public final TagKey<Block> replaceable;
    public final BlockStateProvider groundState;
    public final Holder<PlacedFeature> vegetationFeature;
    public final CaveSurface surface;
    public final IntProvider depth;
    public final float extraBottomBlockChance;
    public final int verticalRange;
    public final float vegetationChance;
    public final IntProvider xzRadius;
    public final float extraEdgeColumnChance;
    
    public VegetationPatchConfiguration(final TagKey<Block> replaceable, final BlockStateProvider groundState, final Holder<PlacedFeature> vegetationFeature, final CaveSurface surface, final IntProvider depth, final float extraBottomBlockChance, final int verticalRange, final float vegetationChance, final IntProvider xzRadius, final float extraEdgeColumnChance) {
        this.replaceable = replaceable;
        this.groundState = groundState;
        this.vegetationFeature = vegetationFeature;
        this.surface = surface;
        this.depth = depth;
        this.extraBottomBlockChance = extraBottomBlockChance;
        this.verticalRange = verticalRange;
        this.vegetationChance = vegetationChance;
        this.xzRadius = xzRadius;
        this.extraEdgeColumnChance = extraEdgeColumnChance;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(TagKey.hashedCodec((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("replaceable").forGetter(config -> config.replaceable), BlockStateProvider.CODEC.fieldOf("ground_state").forGetter(config -> config.groundState), PlacedFeature.CODEC.fieldOf("vegetation_feature").forGetter(config -> config.vegetationFeature), CaveSurface.CODEC.fieldOf("surface").forGetter(config -> config.surface), IntProvider.codec(1, 128).fieldOf("depth").forGetter(config -> config.depth), Codec.floatRange(0.0f, 1.0f).fieldOf("extra_bottom_block_chance").forGetter(config -> config.extraBottomBlockChance), Codec.intRange(1, 256).fieldOf("vertical_range").forGetter(config -> config.verticalRange), Codec.floatRange(0.0f, 1.0f).fieldOf("vegetation_chance").forGetter(config -> config.vegetationChance), IntProvider.CODEC.fieldOf("xz_radius").forGetter(config -> config.xzRadius), Codec.floatRange(0.0f, 1.0f).fieldOf("extra_edge_column_chance").forGetter(config -> config.extraEdgeColumnChance)).apply(instance, VegetationPatchConfiguration::new));
    }
}
