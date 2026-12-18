// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.dimension;

import java.util.function.BiFunction;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.valueproviders.IntProvider;
import java.nio.file.Path;
import net.minecraft.world.level.Level;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Function14;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.timeline.Timeline;
import net.minecraft.core.HolderSet;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;

record DimensionType(boolean hasFixedTime, boolean hasSkyLight, boolean hasCeiling, double coordinateScale, int minY, int height, int logicalHeight, TagKey<Block> infiniburn, float ambientLight, MonsterSettings monsterSettings, Skybox skybox, CardinalLightType cardinalLightType, EnvironmentAttributeMap attributes, HolderSet<Timeline> timelines) {
    public static final int BITS_FOR_Y = 12;
    public static final int MIN_HEIGHT = 16;
    public static final int Y_SIZE = 4064;
    public static final int MAX_Y = 2031;
    public static final int MIN_Y = -2032;
    public static final int WAY_ABOVE_MAX_Y = 32496;
    public static final int WAY_BELOW_MIN_Y = -32512;
    public static final Codec<DimensionType> DIRECT_CODEC;
    public static final Codec<DimensionType> NETWORK_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<DimensionType>> STREAM_CODEC;
    public static final float[] MOON_BRIGHTNESS_PER_PHASE;
    public static final Codec<Holder<DimensionType>> CODEC;
    
    public DimensionType {
        if (height < 16) {
            throw new IllegalStateException("height has to be at least 16");
        }
        if (minY + height > 2032) {
            throw new IllegalStateException("min_y + height cannot be higher than: 2032");
        }
        if (logicalHeight > height) {
            throw new IllegalStateException("logical_height cannot be higher than height");
        }
        if (height % 16 != 0) {
            throw new IllegalStateException("height has to be multiple of 16");
        }
        if (minY % 16 != 0) {
            throw new IllegalStateException("min_y has to be a multiple of 16");
        }
    }
    
    private static Codec<DimensionType> createDirectCodec(final Codec<EnvironmentAttributeMap> attributesCodec) {
        return ExtraCodecs.catchDecoderException((Codec<DimensionType>)RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.optionalFieldOf("has_fixed_time", false).forGetter(DimensionType::hasFixedTime), Codec.BOOL.fieldOf("has_skylight").forGetter(DimensionType::hasSkyLight), Codec.BOOL.fieldOf("has_ceiling").forGetter(DimensionType::hasCeiling), Codec.doubleRange(9.999999747378752E-6, 3.0E7).fieldOf("coordinate_scale").forGetter(DimensionType::coordinateScale), Codec.intRange(-2032, 2031).fieldOf("min_y").forGetter(DimensionType::minY), Codec.intRange(16, 4064).fieldOf("height").forGetter(DimensionType::height), Codec.intRange(0, 4064).fieldOf("logical_height").forGetter(DimensionType::logicalHeight), TagKey.hashedCodec((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("infiniburn").forGetter(DimensionType::infiniburn), Codec.FLOAT.fieldOf("ambient_light").forGetter(DimensionType::ambientLight), MonsterSettings.CODEC.forGetter(DimensionType::monsterSettings), Skybox.CODEC.optionalFieldOf("skybox", Skybox.OVERWORLD).forGetter(DimensionType::skybox), CardinalLightType.CODEC.optionalFieldOf("cardinal_light", CardinalLightType.DEFAULT).forGetter(DimensionType::cardinalLightType), attributesCodec.optionalFieldOf("attributes", EnvironmentAttributeMap.EMPTY).forGetter(DimensionType::attributes), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.TIMELINE).optionalFieldOf("timelines", HolderSet.empty()).forGetter(DimensionType::timelines)).apply(instance, DimensionType::new)));
    }
    
    public static double getTeleportationScale(final DimensionType firstType, final DimensionType secondType) {
        final double coordinateScale = firstType.coordinateScale();
        final double coordinateScale2 = secondType.coordinateScale();
        return coordinateScale / coordinateScale2;
    }
    
    public static Path getStorageFolder(final ResourceKey<Level> dimensionKey, final Path levelFolder) {
        if (dimensionKey == Level.OVERWORLD) {
            return levelFolder;
        }
        if (dimensionKey == Level.END) {
            return levelFolder.resolve("DIM1");
        }
        return (dimensionKey == Level.NETHER) ? levelFolder.resolve("DIM-1") : levelFolder.resolve("dimensions").resolve(dimensionKey.identifier().getNamespace()).resolve(dimensionKey.identifier().getPath());
    }
    
    public IntProvider monsterSpawnLightTest() {
        return this.monsterSettings.monsterSpawnLightTest();
    }
    
    public int monsterSpawnBlockLightLimit() {
        return this.monsterSettings.monsterSpawnBlockLightLimit();
    }
    
    public boolean hasEndFlashes() {
        return this.skybox == Skybox.END;
    }
    
    static {
        DIRECT_CODEC = createDirectCodec(EnvironmentAttributeMap.CODEC);
        NETWORK_CODEC = createDirectCodec(EnvironmentAttributeMap.NETWORK_CODEC);
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<DimensionType>>)Registries.DIMENSION_TYPE);
        MOON_BRIGHTNESS_PER_PHASE = new float[] { 1.0f, 0.75f, 0.5f, 0.25f, 0.0f, 0.25f, 0.5f, 0.75f };
        CODEC = RegistryFileCodec.create(Registries.DIMENSION_TYPE, DimensionType.DIRECT_CODEC);
    }
    
    public enum CardinalLightType implements StringRepresentable
    {
        DEFAULT("default"), 
        NETHER("nether");
        
        public static final Codec<CardinalLightType> CODEC;
        private final String name;
        
        private CardinalLightType(final String name) {
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(CardinalLightType::values);
        }
    }
    
    record MonsterSettings(IntProvider monsterSpawnLightTest, int monsterSpawnBlockLightLimit) {
        public static final MapCodec<MonsterSettings> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(IntProvider.codec(0, 15).fieldOf("monster_spawn_light_level").forGetter(MonsterSettings::monsterSpawnLightTest), Codec.intRange(0, 15).fieldOf("monster_spawn_block_light_limit").forGetter(MonsterSettings::monsterSpawnBlockLightLimit)).apply(instance, MonsterSettings::new));
        }
    }
    
    public enum Skybox implements StringRepresentable
    {
        NONE("none"), 
        OVERWORLD("overworld"), 
        END("end");
        
        public static final Codec<Skybox> CODEC;
        private final String name;
        
        private Skybox(final String name) {
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Skybox::values);
        }
    }
}
