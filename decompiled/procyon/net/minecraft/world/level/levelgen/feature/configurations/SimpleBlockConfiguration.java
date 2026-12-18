// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

record SimpleBlockConfiguration(BlockStateProvider toPlace, boolean scheduleTick) implements FeatureConfiguration {
    public static final Codec<SimpleBlockConfiguration> CODEC;
    
    public SimpleBlockConfiguration(final BlockStateProvider toPlace) {
        this(toPlace, false);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockStateProvider.CODEC.fieldOf("to_place").forGetter(config -> config.toPlace), Codec.BOOL.optionalFieldOf("schedule_tick", false).forGetter(simpleBlockConfiguration -> simpleBlockConfiguration.scheduleTick)).apply(instance, SimpleBlockConfiguration::new));
    }
}
