// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import com.mojang.serialization.Codec;

public class EndGatewayConfiguration implements FeatureConfiguration
{
    public static final Codec<EndGatewayConfiguration> CODEC;
    private final Optional<BlockPos> exit;
    private final boolean exact;
    
    private EndGatewayConfiguration(final Optional<BlockPos> exit, final boolean exact) {
        this.exit = exit;
        this.exact = exact;
    }
    
    public static EndGatewayConfiguration knownExit(final BlockPos exit, final boolean exact) {
        return new EndGatewayConfiguration(Optional.of(exit), exact);
    }
    
    public static EndGatewayConfiguration delayedExitSearch() {
        return new EndGatewayConfiguration(Optional.empty(), false);
    }
    
    public Optional<BlockPos> getExit() {
        return this.exit;
    }
    
    public boolean isExitExact() {
        return this.exact;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockPos.CODEC.optionalFieldOf("exit").forGetter(config -> config.exit), Codec.BOOL.fieldOf("exact").forGetter(config -> config.exact)).apply(instance, EndGatewayConfiguration::new));
    }
}
