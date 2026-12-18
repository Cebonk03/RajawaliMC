// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.material.FluidState;
import com.mojang.serialization.Codec;

public class SpringConfiguration implements FeatureConfiguration
{
    public static final Codec<SpringConfiguration> CODEC;
    public final FluidState state;
    public final boolean requiresBlockBelow;
    public final int rockCount;
    public final int holeCount;
    public final HolderSet<Block> validBlocks;
    
    public SpringConfiguration(final FluidState state, final boolean requiresBlockBelow, final int rockCount, final int holeCount, final HolderSet<Block> validBlocks) {
        this.state = state;
        this.requiresBlockBelow = requiresBlockBelow;
        this.rockCount = rockCount;
        this.holeCount = holeCount;
        this.validBlocks = validBlocks;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(FluidState.CODEC.fieldOf("state").forGetter(config -> config.state), Codec.BOOL.fieldOf("requires_block_below").orElse(true).forGetter(config -> config.requiresBlockBelow), Codec.INT.fieldOf("rock_count").orElse(4).forGetter(config -> config.rockCount), Codec.INT.fieldOf("hole_count").orElse(1).forGetter(config -> config.holeCount), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("valid_blocks").forGetter(config -> config.validBlocks)).apply(instance, SpringConfiguration::new));
    }
}
