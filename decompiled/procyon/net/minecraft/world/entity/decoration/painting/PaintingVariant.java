// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.decoration.painting;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import net.minecraft.resources.Identifier;

record PaintingVariant(int width, int height, Identifier assetId, Optional<Component> title, Optional<Component> author) {
    public static final Codec<PaintingVariant> DIRECT_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, PaintingVariant> DIRECT_STREAM_CODEC;
    public static final Codec<Holder<PaintingVariant>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<PaintingVariant>> STREAM_CODEC;
    
    public int area() {
        return this.width() * this.height();
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.intRange(1, 16).fieldOf("width").forGetter(PaintingVariant::width), ExtraCodecs.intRange(1, 16).fieldOf("height").forGetter(PaintingVariant::height), Identifier.CODEC.fieldOf("asset_id").forGetter(PaintingVariant::assetId), ComponentSerialization.CODEC.optionalFieldOf("title").forGetter(PaintingVariant::title), ComponentSerialization.CODEC.optionalFieldOf("author").forGetter(PaintingVariant::author)).apply(instance, PaintingVariant::new));
        DIRECT_STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, PaintingVariant::width, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, PaintingVariant::height, (StreamCodec<? super RegistryFriendlyByteBuf, Identifier>)Identifier.STREAM_CODEC, PaintingVariant::assetId, (StreamCodec<? super RegistryFriendlyByteBuf, Optional<Component>>)ComponentSerialization.TRUSTED_OPTIONAL_STREAM_CODEC, PaintingVariant::title, (StreamCodec<? super RegistryFriendlyByteBuf, Optional<Component>>)ComponentSerialization.TRUSTED_OPTIONAL_STREAM_CODEC, PaintingVariant::author, PaintingVariant::new);
        CODEC = RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)Registries.PAINTING_VARIANT);
        STREAM_CODEC = ByteBufCodecs.holder(Registries.PAINTING_VARIANT, PaintingVariant.DIRECT_STREAM_CODEC);
    }
}
