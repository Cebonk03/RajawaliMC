// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.ArrayList;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import java.util.List;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import com.mojang.serialization.Codec;

public class FallenTreeConfiguration implements FeatureConfiguration
{
    public static final Codec<FallenTreeConfiguration> CODEC;
    public final BlockStateProvider trunkProvider;
    public final IntProvider logLength;
    public final List<TreeDecorator> stumpDecorators;
    public final List<TreeDecorator> logDecorators;
    
    protected FallenTreeConfiguration(final BlockStateProvider trunkProvider, final IntProvider logLength, final List<TreeDecorator> stumpDecorators, final List<TreeDecorator> logDecorators) {
        this.trunkProvider = trunkProvider;
        this.logLength = logLength;
        this.stumpDecorators = stumpDecorators;
        this.logDecorators = logDecorators;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockStateProvider.CODEC.fieldOf("trunk_provider").forGetter(fallenTreeConfiguration -> fallenTreeConfiguration.trunkProvider), IntProvider.codec(0, 16).fieldOf("log_length").forGetter(fallenTreeConfiguration -> fallenTreeConfiguration.logLength), TreeDecorator.CODEC.listOf().fieldOf("stump_decorators").forGetter(fallenTreeConfiguration -> fallenTreeConfiguration.stumpDecorators), TreeDecorator.CODEC.listOf().fieldOf("log_decorators").forGetter(fallenTreeConfiguration -> fallenTreeConfiguration.logDecorators)).apply(instance, FallenTreeConfiguration::new));
    }
    
    public static class FallenTreeConfigurationBuilder
    {
        private final BlockStateProvider trunkProvider;
        private final IntProvider logLength;
        private List<TreeDecorator> stumpDecorators;
        private List<TreeDecorator> logDecorators;
        
        public FallenTreeConfigurationBuilder(final BlockStateProvider trunkProvider, final IntProvider logLength) {
            this.stumpDecorators = new ArrayList<TreeDecorator>();
            this.logDecorators = new ArrayList<TreeDecorator>();
            this.trunkProvider = trunkProvider;
            this.logLength = logLength;
        }
        
        public FallenTreeConfigurationBuilder stumpDecorators(final List<TreeDecorator> stumpDecorators) {
            this.stumpDecorators = stumpDecorators;
            return this;
        }
        
        public FallenTreeConfigurationBuilder logDecorators(final List<TreeDecorator> logDecorators) {
            this.logDecorators = logDecorators;
            return this;
        }
        
        public FallenTreeConfiguration build() {
            return new FallenTreeConfiguration(this.trunkProvider, this.logLength, this.stumpDecorators, this.logDecorators);
        }
    }
}
