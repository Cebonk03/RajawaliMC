// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.equipment.trim;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.resources.Identifier;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.world.item.equipment.EquipmentAssets;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.base.Function;
import com.google.common.collect.Maps;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.resources.ResourceKey;
import java.util.Map;

record MaterialAssetGroup(AssetInfo base, Map<ResourceKey<EquipmentAsset>, AssetInfo> overrides) {
    public static final String SEPARATOR = "_";
    public static final MapCodec<MaterialAssetGroup> MAP_CODEC;
    public static final StreamCodec<ByteBuf, MaterialAssetGroup> STREAM_CODEC;
    public static final MaterialAssetGroup QUARTZ;
    public static final MaterialAssetGroup IRON;
    public static final MaterialAssetGroup NETHERITE;
    public static final MaterialAssetGroup REDSTONE;
    public static final MaterialAssetGroup COPPER;
    public static final MaterialAssetGroup GOLD;
    public static final MaterialAssetGroup EMERALD;
    public static final MaterialAssetGroup DIAMOND;
    public static final MaterialAssetGroup LAPIS;
    public static final MaterialAssetGroup AMETHYST;
    public static final MaterialAssetGroup RESIN;
    
    public static MaterialAssetGroup create(final String name) {
        return new MaterialAssetGroup(new AssetInfo(name), Map.of());
    }
    
    public static MaterialAssetGroup create(final String name, final Map<ResourceKey<EquipmentAsset>, String> overrides) {
        return new MaterialAssetGroup(new AssetInfo(name), Map.copyOf((Map<? extends ResourceKey<EquipmentAsset>, ? extends AssetInfo>)Maps.transformValues((Map<? extends K, String>)overrides, (Function<? super String, ? extends V>)AssetInfo::new)));
    }
    
    public AssetInfo assetId(final ResourceKey<EquipmentAsset> assetKey) {
        return this.overrides.getOrDefault(assetKey, this.base);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(AssetInfo.CODEC.fieldOf("asset_name").forGetter(MaterialAssetGroup::base), Codec.unboundedMap(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)EquipmentAssets.ROOT_ID), AssetInfo.CODEC).optionalFieldOf("override_armor_assets", Map.of()).forGetter(MaterialAssetGroup::overrides)).apply(instance, MaterialAssetGroup::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, AssetInfo>)AssetInfo.STREAM_CODEC, MaterialAssetGroup::base, ByteBufCodecs.map((IntFunction<? extends Map>)Object2ObjectOpenHashMap::new, (StreamCodec<? super ByteBuf, ResourceKey<Object>>)ResourceKey.streamCodec((ResourceKey<? extends Registry<Object>>)EquipmentAssets.ROOT_ID), (StreamCodec<? super ByteBuf, AssetInfo>)AssetInfo.STREAM_CODEC), MaterialAssetGroup::overrides, MaterialAssetGroup::new);
        QUARTZ = create("quartz");
        IRON = create("iron", Map.of(EquipmentAssets.IRON, "iron_darker"));
        NETHERITE = create("netherite", Map.of(EquipmentAssets.NETHERITE, "netherite_darker"));
        REDSTONE = create("redstone");
        COPPER = create("copper", Map.of(EquipmentAssets.COPPER, "copper_darker"));
        GOLD = create("gold", Map.of(EquipmentAssets.GOLD, "gold_darker"));
        EMERALD = create("emerald");
        DIAMOND = create("diamond", Map.of(EquipmentAssets.DIAMOND, "diamond_darker"));
        LAPIS = create("lapis");
        AMETHYST = create("amethyst");
        RESIN = create("resin");
    }
    
    record AssetInfo(String suffix) {
        public static final Codec<AssetInfo> CODEC;
        public static final StreamCodec<ByteBuf, AssetInfo> STREAM_CODEC;
        
        public AssetInfo {
            if (!Identifier.isValidPath(suffix)) {
                throw new IllegalArgumentException("Invalid string to use as a resource path element: " + suffix);
            }
        }
        
        static {
            CODEC = ExtraCodecs.RESOURCE_PATH_CODEC.xmap((java.util.function.Function<? super String, ? extends AssetInfo>)AssetInfo::new, (java.util.function.Function<? super AssetInfo, ? extends String>)AssetInfo::suffix);
            STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map((java.util.function.Function<? super String, ? extends AssetInfo>)AssetInfo::new, (java.util.function.Function<? super AssetInfo, ? extends String>)AssetInfo::suffix);
        }
    }
}
