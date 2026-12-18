// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockStateMatchTest;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
import com.mojang.serialization.Codec;

public class ReplaceBlockConfiguration implements FeatureConfiguration
{
    public static final Codec<ReplaceBlockConfiguration> CODEC;
    public final List<OreConfiguration.TargetBlockState> targetStates;
    
    public ReplaceBlockConfiguration(final BlockState targetState, final BlockState state) {
        this(ImmutableList.of(OreConfiguration.target(new BlockStateMatchTest(targetState), state)));
    }
    
    public ReplaceBlockConfiguration(final List<OreConfiguration.TargetBlockState> targetStates) {
        this.targetStates = targetStates;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.list(OreConfiguration.TargetBlockState.CODEC).fieldOf("targets").forGetter(config -> config.targetStates)).apply(instance, ReplaceBlockConfiguration::new));
    }
}
