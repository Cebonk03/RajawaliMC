// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public class NoneFeatureConfiguration implements FeatureConfiguration
{
    public static final NoneFeatureConfiguration INSTANCE;
    public static final Codec<NoneFeatureConfiguration> CODEC;
    
    static {
        INSTANCE = new NoneFeatureConfiguration();
        CODEC = MapCodec.unitCodec(NoneFeatureConfiguration.INSTANCE);
    }
}
