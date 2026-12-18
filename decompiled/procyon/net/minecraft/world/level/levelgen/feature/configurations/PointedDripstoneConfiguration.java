// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

public class PointedDripstoneConfiguration implements FeatureConfiguration
{
    public static final Codec<PointedDripstoneConfiguration> CODEC;
    public final float chanceOfTallerDripstone;
    public final float chanceOfDirectionalSpread;
    public final float chanceOfSpreadRadius2;
    public final float chanceOfSpreadRadius3;
    
    public PointedDripstoneConfiguration(final float chanceOfTallerDripstone, final float chanceOfDirectionalSpread, final float chanceOfSpreadRadius2, final float chanceOfSpreadRadius3) {
        this.chanceOfTallerDripstone = chanceOfTallerDripstone;
        this.chanceOfDirectionalSpread = chanceOfDirectionalSpread;
        this.chanceOfSpreadRadius2 = chanceOfSpreadRadius2;
        this.chanceOfSpreadRadius3 = chanceOfSpreadRadius3;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.floatRange(0.0f, 1.0f).fieldOf("chance_of_taller_dripstone").orElse(0.2f).forGetter(config -> config.chanceOfTallerDripstone), Codec.floatRange(0.0f, 1.0f).fieldOf("chance_of_directional_spread").orElse(0.7f).forGetter(config -> config.chanceOfDirectionalSpread), Codec.floatRange(0.0f, 1.0f).fieldOf("chance_of_spread_radius2").orElse(0.5f).forGetter(config -> config.chanceOfSpreadRadius2), Codec.floatRange(0.0f, 1.0f).fieldOf("chance_of_spread_radius3").orElse(0.5f).forGetter(config -> config.chanceOfSpreadRadius3)).apply(instance, PointedDripstoneConfiguration::new));
    }
}
