// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.RegistryAccess;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Codec;

record WorldGenSettings(WorldOptions options, WorldDimensions dimensions) {
    public static final Codec<WorldGenSettings> CODEC;
    
    public static <T> DataResult<T> encode(final DynamicOps<T> ops, final WorldOptions options, final WorldDimensions dimensions) {
        return WorldGenSettings.CODEC.encodeStart(ops, new WorldGenSettings(options, dimensions));
    }
    
    public static <T> DataResult<T> encode(final DynamicOps<T> ops, final WorldOptions options, final RegistryAccess registryAccess) {
        return encode(ops, options, new WorldDimensions(registryAccess.lookupOrThrow((ResourceKey<? extends Registry<? extends LevelStem>>)Registries.LEVEL_STEM)));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(WorldOptions.CODEC.forGetter(WorldGenSettings::options), WorldDimensions.CODEC.forGetter(WorldGenSettings::dimensions)).apply(instance, instance.stable(WorldGenSettings::new)));
    }
}
