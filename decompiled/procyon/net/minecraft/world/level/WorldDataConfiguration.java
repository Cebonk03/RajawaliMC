// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.flag.FeatureFlags;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.flag.FeatureFlagSet;

record WorldDataConfiguration(DataPackConfig dataPacks, FeatureFlagSet enabledFeatures) {
    public static final String ENABLED_FEATURES_ID = "enabled_features";
    public static final MapCodec<WorldDataConfiguration> MAP_CODEC;
    public static final Codec<WorldDataConfiguration> CODEC;
    public static final WorldDataConfiguration DEFAULT;
    
    public WorldDataConfiguration expandFeatures(final FeatureFlagSet newFeatures) {
        return new WorldDataConfiguration(this.dataPacks, this.enabledFeatures.join(newFeatures));
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DataPackConfig.CODEC.lenientOptionalFieldOf("DataPacks", DataPackConfig.DEFAULT).forGetter(WorldDataConfiguration::dataPacks), FeatureFlags.CODEC.lenientOptionalFieldOf("enabled_features", FeatureFlags.DEFAULT_FLAGS).forGetter(WorldDataConfiguration::enabledFeatures)).apply(instance, WorldDataConfiguration::new));
        CODEC = WorldDataConfiguration.MAP_CODEC.codec();
        DEFAULT = new WorldDataConfiguration(DataPackConfig.DEFAULT, FeatureFlags.DEFAULT_FLAGS);
    }
}
