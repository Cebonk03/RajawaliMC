// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;
import java.util.List;
import com.mojang.serialization.Codec;

public class SpikeConfiguration implements FeatureConfiguration
{
    public static final Codec<SpikeConfiguration> CODEC;
    private final boolean crystalInvulnerable;
    private final List<SpikeFeature.EndSpike> spikes;
    private final BlockPos crystalBeamTarget;
    
    public SpikeConfiguration(final boolean crystalInvulnerable, final List<SpikeFeature.EndSpike> spikes, final BlockPos crystalBeamTarget) {
        this(crystalInvulnerable, spikes, Optional.ofNullable(crystalBeamTarget));
    }
    
    private SpikeConfiguration(final boolean crystalInvulnerable, final List<SpikeFeature.EndSpike> spikes, final Optional<BlockPos> crystalBeamTarget) {
        this.crystalInvulnerable = crystalInvulnerable;
        this.spikes = spikes;
        this.crystalBeamTarget = crystalBeamTarget.orElse(null);
    }
    
    public boolean isCrystalInvulnerable() {
        return this.crystalInvulnerable;
    }
    
    public List<SpikeFeature.EndSpike> getSpikes() {
        return this.spikes;
    }
    
    public BlockPos getCrystalBeamTarget() {
        return this.crystalBeamTarget;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.fieldOf("crystal_invulnerable").orElse(false).forGetter(config -> config.crystalInvulnerable), SpikeFeature.EndSpike.CODEC.listOf().fieldOf("spikes").forGetter(config -> config.spikes), BlockPos.CODEC.optionalFieldOf("crystal_beam_target").forGetter(config -> Optional.ofNullable(config.crystalBeamTarget))).apply(instance, SpikeConfiguration::new));
    }
}
