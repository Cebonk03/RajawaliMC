// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;

record BannerPattern(Identifier assetId, String translationKey) {
    public static final Codec<BannerPattern> DIRECT_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, BannerPattern> DIRECT_STREAM_CODEC;
    public static final Codec<Holder<BannerPattern>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<BannerPattern>> STREAM_CODEC;
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(Identifier.CODEC.fieldOf("asset_id").forGetter(BannerPattern::assetId), Codec.STRING.fieldOf("translation_key").forGetter(BannerPattern::translationKey)).apply(instance, BannerPattern::new));
        DIRECT_STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Identifier>)Identifier.STREAM_CODEC, BannerPattern::assetId, (StreamCodec<? super RegistryFriendlyByteBuf, String>)ByteBufCodecs.STRING_UTF8, BannerPattern::translationKey, BannerPattern::new);
        CODEC = RegistryFileCodec.create(Registries.BANNER_PATTERN, BannerPattern.DIRECT_CODEC);
        STREAM_CODEC = ByteBufCodecs.holder(Registries.BANNER_PATTERN, BannerPattern.DIRECT_STREAM_CODEC);
    }
}
