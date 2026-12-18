/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;

public record WorldGenSettings(WorldOptions options, WorldDimensions dimensions) {
    public static final Codec<WorldGenSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(WorldOptions.CODEC.forGetter(WorldGenSettings::options), WorldDimensions.CODEC.forGetter(WorldGenSettings::dimensions)).apply((Applicative<WorldGenSettings, ?>)instance, instance.stable(WorldGenSettings::new)));
    private static transient /* synthetic */ String JPJIMUajtK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static <T> DataResult<T> encode(DynamicOps<T> ops, WorldOptions options, WorldDimensions dimensions) {
        return CODEC.encodeStart(ops, new WorldGenSettings(options, dimensions));
    }

    public static <T> DataResult<T> encode(DynamicOps<T> ops, WorldOptions options, RegistryAccess registryAccess) {
        return WorldGenSettings.encode(ops, options, new WorldDimensions((Registry<LevelStem>)registryAccess.lookupOrThrow(Registries.LEVEL_STEM)));
    }
}

