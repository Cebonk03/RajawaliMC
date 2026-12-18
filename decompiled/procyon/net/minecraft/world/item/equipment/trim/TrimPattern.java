// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.equipment.trim;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

record TrimPattern(Identifier assetId, Component description, boolean decal) {
    public static final Codec<TrimPattern> DIRECT_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, TrimPattern> DIRECT_STREAM_CODEC;
    public static final Codec<Holder<TrimPattern>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<TrimPattern>> STREAM_CODEC;
    
    public Component copyWithStyle(final Holder<TrimMaterial> material) {
        return this.description.copy().withStyle(material.value().description().getStyle());
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(Identifier.CODEC.fieldOf("asset_id").forGetter(TrimPattern::assetId), ComponentSerialization.CODEC.fieldOf("description").forGetter(TrimPattern::description), Codec.BOOL.fieldOf("decal").orElse(false).forGetter(TrimPattern::decal)).apply(instance, TrimPattern::new));
        DIRECT_STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Identifier>)Identifier.STREAM_CODEC, TrimPattern::assetId, (StreamCodec<? super RegistryFriendlyByteBuf, Component>)ComponentSerialization.STREAM_CODEC, TrimPattern::description, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, TrimPattern::decal, TrimPattern::new);
        CODEC = RegistryFileCodec.create(Registries.TRIM_PATTERN, TrimPattern.DIRECT_CODEC);
        STREAM_CODEC = ByteBufCodecs.holder(Registries.TRIM_PATTERN, TrimPattern.DIRECT_STREAM_CODEC);
    }
}
