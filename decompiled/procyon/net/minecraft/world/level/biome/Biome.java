// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import net.minecraft.util.StringRepresentable;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.world.attribute.EnvironmentAttribute;
import java.util.List;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.DryFoliageColor;
import net.minecraft.world.level.FoliageColor;
import java.util.function.Supplier;
import net.minecraft.world.level.GrassColor;
import net.minecraft.util.Mth;
import java.util.Optional;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.LightLayer;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import it.unimi.dsi.fastutil.longs.Long2FloatLinkedOpenHashMap;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public final class Biome
{
    public static final Codec<Biome> DIRECT_CODEC;
    public static final Codec<Biome> NETWORK_CODEC;
    public static final Codec<Holder<Biome>> CODEC;
    public static final Codec<HolderSet<Biome>> LIST_CODEC;
    private static final PerlinSimplexNoise TEMPERATURE_NOISE;
    static final PerlinSimplexNoise FROZEN_TEMPERATURE_NOISE;
    @Deprecated(forRemoval = true)
    public static final PerlinSimplexNoise BIOME_INFO_NOISE;
    private static final int TEMPERATURE_CACHE_SIZE = 1024;
    public final ClimateSettings climateSettings;
    private final BiomeGenerationSettings generationSettings;
    private final MobSpawnSettings mobSettings;
    private final EnvironmentAttributeMap attributes;
    private final BiomeSpecialEffects specialEffects;
    private final ThreadLocal<Long2FloatLinkedOpenHashMap> temperatureCache;
    
    Biome(final ClimateSettings climateSettings, final EnvironmentAttributeMap attributes, final BiomeSpecialEffects specialEffects, final BiomeGenerationSettings generationSettings, final MobSpawnSettings mobSettings) {
        this.temperatureCache = ThreadLocal.withInitial(() -> {
            final Long2FloatLinkedOpenHashMap map = new Long2FloatLinkedOpenHashMap(1024, 0.25f) {
                @Override
                protected void rehash(final int newSize) {
                }
            };
            map.defaultReturnValue(Float.NaN);
            return map;
        });
        this.climateSettings = climateSettings;
        this.generationSettings = generationSettings;
        this.mobSettings = mobSettings;
        this.attributes = attributes;
        this.specialEffects = specialEffects;
    }
    
    public MobSpawnSettings getMobSettings() {
        return this.mobSettings;
    }
    
    public boolean hasPrecipitation() {
        return this.climateSettings.hasPrecipitation();
    }
    
    public Precipitation getPrecipitationAt(final BlockPos pos, final int seaLevel) {
        if (!this.hasPrecipitation()) {
            return Precipitation.NONE;
        }
        return this.coldEnoughToSnow(pos, seaLevel) ? Precipitation.SNOW : Precipitation.RAIN;
    }
    
    private float getHeightAdjustedTemperature(final BlockPos pos, final int seaLevel) {
        final float f = this.climateSettings.temperatureModifier.modifyTemperature(pos, this.getBaseTemperature());
        final int i = seaLevel + 17;
        if (pos.getY() > i) {
            final float f2 = (float)(Biome.TEMPERATURE_NOISE.getValue(pos.getX() / 8.0f, pos.getZ() / 8.0f, false) * 8.0);
            return f - (f2 + pos.getY() - i) * 0.05f / 40.0f;
        }
        return f;
    }
    
    @Deprecated
    public float getTemperature(final BlockPos pos, final int seaLevel) {
        return this.getHeightAdjustedTemperature(pos, seaLevel);
    }
    
    public boolean shouldFreeze(final LevelReader level, final BlockPos pos) {
        return this.shouldFreeze(level, pos, true);
    }
    
    public boolean shouldFreeze(final LevelReader level, final BlockPos water, final boolean mustBeAtEdge) {
        if (this.warmEnoughToRain(water, level.getSeaLevel())) {
            return false;
        }
        if (level.isInsideBuildHeight(water.getY()) && (UniverseConfig.disableSnowLightChecks || level.getBrightness(LightLayer.BLOCK, water) < 10)) {
            final BlockState blockState = level.getBlockState(water);
            if (blockState.getFluidState().getType() == Fluids.WATER && blockState.getBlock() instanceof LiquidBlock) {
                if (!mustBeAtEdge) {
                    return true;
                }
                final boolean flag = level.isWaterAt(water.west()) && level.isWaterAt(water.east()) && level.isWaterAt(water.north()) && level.isWaterAt(water.south());
                if (!flag) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public boolean coldEnoughToSnow(final BlockPos pos, final int seaLevel) {
        return !this.warmEnoughToRain(pos, seaLevel);
    }
    
    public boolean warmEnoughToRain(final BlockPos pos, final int seaLevel) {
        return this.getTemperature(pos, seaLevel) >= 0.15f;
    }
    
    public boolean shouldMeltFrozenOceanIcebergSlightly(final BlockPos pos, final int seaLevel) {
        return this.getTemperature(pos, seaLevel) > 0.1f;
    }
    
    public boolean shouldSnow(final LevelReader level, final BlockPos pos) {
        if (this.getPrecipitationAt(pos, level.getSeaLevel()) != Precipitation.SNOW) {
            return false;
        }
        if (level.isInsideBuildHeight(pos.getY()) && level.getBrightness(LightLayer.BLOCK, pos) < 10) {
            final BlockState blockState = level.getBlockState(pos);
            if ((blockState.isAir() || blockState.is(Blocks.SNOW)) && Blocks.SNOW.defaultBlockState().canSurvive(level, pos)) {
                return true;
            }
        }
        return false;
    }
    
    public BiomeGenerationSettings getGenerationSettings() {
        return this.generationSettings;
    }
    
    public int getGrassColor(final double posX, final double posZ) {
        final int baseGrassColor = this.getBaseGrassColor();
        return this.specialEffects.grassColorModifier().modifyColor(posX, posZ, baseGrassColor);
    }
    
    private int getBaseGrassColor() {
        final Optional<Integer> optional = this.specialEffects.grassColorOverride();
        return optional.isPresent() ? optional.get() : this.getGrassColorFromTexture();
    }
    
    private int getGrassColorFromTexture() {
        final double d = Mth.clamp(this.climateSettings.temperature, 0.0f, 1.0f);
        final double d2 = Mth.clamp(this.climateSettings.downfall, 0.0f, 1.0f);
        return GrassColor.get(d, d2);
    }
    
    public int getFoliageColor() {
        return this.specialEffects.foliageColorOverride().orElseGet(this::getFoliageColorFromTexture);
    }
    
    private int getFoliageColorFromTexture() {
        final double d = Mth.clamp(this.climateSettings.temperature, 0.0f, 1.0f);
        final double d2 = Mth.clamp(this.climateSettings.downfall, 0.0f, 1.0f);
        return FoliageColor.get(d, d2);
    }
    
    public int getDryFoliageColor() {
        return this.specialEffects.dryFoliageColorOverride().orElseGet(this::getDryFoliageColorFromTexture);
    }
    
    private int getDryFoliageColorFromTexture() {
        final double d = Mth.clamp(this.climateSettings.temperature, 0.0f, 1.0f);
        final double d2 = Mth.clamp(this.climateSettings.downfall, 0.0f, 1.0f);
        return DryFoliageColor.get(d, d2);
    }
    
    public float getBaseTemperature() {
        return this.climateSettings.temperature;
    }
    
    public EnvironmentAttributeMap getAttributes() {
        return this.attributes;
    }
    
    public BiomeSpecialEffects getSpecialEffects() {
        return this.specialEffects;
    }
    
    public int getWaterColor() {
        return this.specialEffects.waterColor();
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(ClimateSettings.CODEC.forGetter(biome -> biome.climateSettings), EnvironmentAttributeMap.CODEC_ONLY_POSITIONAL.optionalFieldOf("attributes", EnvironmentAttributeMap.EMPTY).forGetter(biome -> biome.attributes), BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter(biome -> biome.specialEffects), BiomeGenerationSettings.CODEC.forGetter(biome -> biome.generationSettings), MobSpawnSettings.CODEC.forGetter(biome -> biome.mobSettings)).apply(instance, Biome::new));
        NETWORK_CODEC = RecordCodecBuilder.create(instance -> instance.group(ClimateSettings.CODEC.forGetter(biome -> biome.climateSettings), EnvironmentAttributeMap.NETWORK_CODEC.optionalFieldOf("attributes", EnvironmentAttributeMap.EMPTY).forGetter(biome -> biome.attributes), BiomeSpecialEffects.CODEC.fieldOf("effects").forGetter(biome -> biome.specialEffects)).apply(instance, (climateSettings, attributes, specialEffects) -> new Biome(climateSettings, attributes, specialEffects, BiomeGenerationSettings.EMPTY, MobSpawnSettings.EMPTY)));
        CODEC = RegistryFileCodec.create(Registries.BIOME, Biome.DIRECT_CODEC);
        LIST_CODEC = RegistryCodecs.homogeneousList(Registries.BIOME, Biome.DIRECT_CODEC);
        TEMPERATURE_NOISE = new PerlinSimplexNoise(new WorldgenRandom(new LegacyRandomSource(1234L)), ImmutableList.of(0));
        FROZEN_TEMPERATURE_NOISE = new PerlinSimplexNoise(new WorldgenRandom(new LegacyRandomSource(3456L)), ImmutableList.of(-2, -1, 0));
        BIOME_INFO_NOISE = new PerlinSimplexNoise(new WorldgenRandom(new LegacyRandomSource(2345L)), ImmutableList.of(0));
    }
    
    public static class BiomeBuilder
    {
        private boolean hasPrecipitation;
        private Float temperature;
        private TemperatureModifier temperatureModifier;
        private Float downfall;
        private final EnvironmentAttributeMap.Builder attributes;
        private BiomeSpecialEffects specialEffects;
        private MobSpawnSettings mobSpawnSettings;
        private BiomeGenerationSettings generationSettings;
        
        public BiomeBuilder() {
            this.hasPrecipitation = true;
            this.temperatureModifier = TemperatureModifier.NONE;
            this.attributes = EnvironmentAttributeMap.builder();
        }
        
        public BiomeBuilder hasPrecipitation(final boolean hasPrecipitation) {
            this.hasPrecipitation = hasPrecipitation;
            return this;
        }
        
        public BiomeBuilder temperature(final float temperature) {
            this.temperature = temperature;
            return this;
        }
        
        public BiomeBuilder downfall(final float downfall) {
            this.downfall = downfall;
            return this;
        }
        
        public BiomeBuilder putAttributes(final EnvironmentAttributeMap attributes) {
            this.attributes.putAll(attributes);
            return this;
        }
        
        public BiomeBuilder putAttributes(final EnvironmentAttributeMap.Builder builder) {
            return this.putAttributes(builder.build());
        }
        
        public <Value> BiomeBuilder setAttribute(final EnvironmentAttribute<Value> attribute, final Value value) {
            this.attributes.set(attribute, value);
            return this;
        }
        
        public <Value, Parameter> BiomeBuilder modifyAttribute(final EnvironmentAttribute<Value> attribute, final AttributeModifier<Value, Parameter> modifier, final Parameter parameter) {
            this.attributes.modify(attribute, modifier, parameter);
            return this;
        }
        
        public BiomeBuilder specialEffects(final BiomeSpecialEffects effects) {
            this.specialEffects = effects;
            return this;
        }
        
        public BiomeBuilder mobSpawnSettings(final MobSpawnSettings mobSpawnSettings) {
            this.mobSpawnSettings = mobSpawnSettings;
            return this;
        }
        
        public BiomeBuilder generationSettings(final BiomeGenerationSettings generationSettings) {
            this.generationSettings = generationSettings;
            return this;
        }
        
        public BiomeBuilder temperatureAdjustment(final TemperatureModifier temperatureSettings) {
            this.temperatureModifier = temperatureSettings;
            return this;
        }
        
        public Biome build() {
            if (this.temperature != null && this.downfall != null && this.specialEffects != null && this.mobSpawnSettings != null && this.generationSettings != null) {
                return new Biome(new ClimateSettings(this.hasPrecipitation, this.temperature, this.temperatureModifier, this.downfall), this.attributes.build(), this.specialEffects, this.generationSettings, this.mobSpawnSettings);
            }
            throw new IllegalStateException("You are missing parameters to build a proper biome\n" + String.valueOf(this));
        }
        
        @Override
        public String toString() {
            return "BiomeBuilder{\nhasPrecipitation=" + this.hasPrecipitation + ",\ntemperature=" + this.temperature + ",\ntemperatureModifier=" + String.valueOf(this.temperatureModifier) + ",\ndownfall=" + this.downfall + ",\nspecialEffects=" + String.valueOf(this.specialEffects) + ",\nmobSpawnSettings=" + String.valueOf(this.mobSpawnSettings) + ",\ngenerationSettings=" + String.valueOf(this.generationSettings) + ",\n}";
        }
    }
    
    record ClimateSettings(boolean hasPrecipitation, float temperature, TemperatureModifier temperatureModifier, float downfall) {
        public static final MapCodec<ClimateSettings> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.BOOL.fieldOf("has_precipitation").forGetter(settings -> settings.hasPrecipitation), Codec.FLOAT.fieldOf("temperature").forGetter(settings -> settings.temperature), TemperatureModifier.CODEC.optionalFieldOf("temperature_modifier", TemperatureModifier.NONE).forGetter(settings -> settings.temperatureModifier), Codec.FLOAT.fieldOf("downfall").forGetter(settings -> settings.downfall)).apply(instance, ClimateSettings::new));
        }
    }
    
    public enum Precipitation implements StringRepresentable
    {
        NONE("none"), 
        RAIN("rain"), 
        SNOW("snow");
        
        public static final Codec<Precipitation> CODEC;
        private final String name;
        
        private Precipitation(final String name) {
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Precipitation::values);
        }
    }
    
    public enum TemperatureModifier implements StringRepresentable permits Biome$TemperatureModifier$1, Biome$TemperatureModifier$2
    {
        NONE("none") {
            @Override
            public float modifyTemperature(final BlockPos pos, final float temperature) {
                return temperature;
            }
        }, 
        FROZEN("frozen") {
            @Override
            public float modifyTemperature(final BlockPos pos, final float temperature) {
                final double d = Biome.FROZEN_TEMPERATURE_NOISE.getValue(pos.getX() * 0.05, pos.getZ() * 0.05, false) * 7.0;
                final double value = Biome.BIOME_INFO_NOISE.getValue(pos.getX() * 0.2, pos.getZ() * 0.2, false);
                final double d2 = d + value;
                if (d2 < 0.3) {
                    final double value2 = Biome.BIOME_INFO_NOISE.getValue(pos.getX() * 0.09, pos.getZ() * 0.09, false);
                    if (value2 < 0.8) {
                        return 0.2f;
                    }
                }
                return temperature;
            }
        };
        
        private final String name;
        public static final Codec<TemperatureModifier> CODEC;
        
        public abstract float modifyTemperature(final BlockPos p0, final float p1);
        
        private TemperatureModifier(final String name) {
            this.name = name;
        }
        
        public String getName() {
            return this.name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(TemperatureModifier::values);
        }
    }
}
