// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.equipment.trim;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;

record TrimMaterial(MaterialAssetGroup assets, Component description) {
    public static final Codec<TrimMaterial> DIRECT_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, TrimMaterial> DIRECT_STREAM_CODEC;
    public static final Codec<Holder<TrimMaterial>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<TrimMaterial>> STREAM_CODEC;
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(MaterialAssetGroup.MAP_CODEC.forGetter(TrimMaterial::assets), ComponentSerialization.CODEC.fieldOf("description").forGetter(TrimMaterial::description)).apply(instance, TrimMaterial::new));
        DIRECT_STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, MaterialAssetGroup>)MaterialAssetGroup.STREAM_CODEC, TrimMaterial::assets, (StreamCodec<? super RegistryFriendlyByteBuf, Component>)ComponentSerialization.STREAM_CODEC, TrimMaterial::description, TrimMaterial::new);
        CODEC = RegistryFileCodec.create(Registries.TRIM_MATERIAL, TrimMaterial.DIRECT_CODEC);
        STREAM_CODEC = ByteBufCodecs.holder(Registries.TRIM_MATERIAL, TrimMaterial.DIRECT_STREAM_CODEC);
    }
}
