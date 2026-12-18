// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.presets;

import net.minecraft.resources.RegistryFileCodec;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.DataResult;
import java.util.Optional;
import net.minecraft.world.level.levelgen.WorldDimensions;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public class WorldPreset
{
    public static final Codec<WorldPreset> DIRECT_CODEC;
    public static final Codec<Holder<WorldPreset>> CODEC;
    private final Map<ResourceKey<LevelStem>, LevelStem> dimensions;
    
    public WorldPreset(final Map<ResourceKey<LevelStem>, LevelStem> dimensions) {
        this.dimensions = dimensions;
    }
    
    private ImmutableMap<ResourceKey<LevelStem>, LevelStem> dimensionsInOrder() {
        final ImmutableMap.Builder<ResourceKey<LevelStem>, LevelStem> builder = ImmutableMap.builder();
        WorldDimensions.keysInOrder(this.dimensions.keySet().stream()).forEach(resourceKey -> {
            final LevelStem levelStem = this.dimensions.get(resourceKey);
            if (levelStem != null) {
                builder.put(resourceKey, levelStem);
            }
            return;
        });
        return builder.build();
    }
    
    public WorldDimensions createWorldDimensions() {
        return new WorldDimensions(this.dimensionsInOrder());
    }
    
    public Optional<LevelStem> overworld() {
        return Optional.ofNullable(this.dimensions.get(LevelStem.OVERWORLD));
    }
    
    private static DataResult<WorldPreset> requireOverworld(final WorldPreset preset) {
        return preset.overworld().isEmpty() ? DataResult.error(() -> "Missing overworld dimension") : DataResult.success(preset, Lifecycle.stable());
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.unboundedMap(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.LEVEL_STEM), LevelStem.CODEC).fieldOf("dimensions").forGetter(worldPreset -> worldPreset.dimensions)).apply(instance, WorldPreset::new)).validate(WorldPreset::requireOverworld);
        CODEC = RegistryFileCodec.create(Registries.WORLD_PRESET, WorldPreset.DIRECT_CODEC);
    }
}
