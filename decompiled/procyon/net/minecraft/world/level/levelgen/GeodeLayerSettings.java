// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

public class GeodeLayerSettings
{
    private static final Codec<Double> LAYER_RANGE;
    public static final Codec<GeodeLayerSettings> CODEC;
    public final double filling;
    public final double innerLayer;
    public final double middleLayer;
    public final double outerLayer;
    
    public GeodeLayerSettings(final double filling, final double innerLayer, final double middleLayer, final double outerLayer) {
        this.filling = filling;
        this.innerLayer = innerLayer;
        this.middleLayer = middleLayer;
        this.outerLayer = outerLayer;
    }
    
    static {
        LAYER_RANGE = Codec.doubleRange(0.01, 50.0);
        CODEC = RecordCodecBuilder.create(instance -> instance.group(GeodeLayerSettings.LAYER_RANGE.fieldOf("filling").orElse(1.7).forGetter(geodeLayerSettings -> geodeLayerSettings.filling), GeodeLayerSettings.LAYER_RANGE.fieldOf("inner_layer").orElse(2.2).forGetter(geodeLayerSettings -> geodeLayerSettings.innerLayer), GeodeLayerSettings.LAYER_RANGE.fieldOf("middle_layer").orElse(3.2).forGetter(geodeLayerSettings -> geodeLayerSettings.middleLayer), GeodeLayerSettings.LAYER_RANGE.fieldOf("outer_layer").orElse(4.2).forGetter(geodeLayerSettings -> geodeLayerSettings.outerLayer)).apply(instance, GeodeLayerSettings::new));
    }
}
