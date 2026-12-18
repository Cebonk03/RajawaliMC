// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.variant;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.minecraft.core.ClientAsset;

record ModelAndTexture<T>(T model, ClientAsset.ResourceTexture asset) {
    public ModelAndTexture(final T model, final Identifier assetId) {
        this(model, new ClientAsset.ResourceTexture(assetId));
    }
    
    public static <T> MapCodec<ModelAndTexture<T>> codec(final Codec<T> modelCodec, final T defaultModel) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(modelCodec.optionalFieldOf("model", defaultModel).forGetter(ModelAndTexture::model), ClientAsset.ResourceTexture.DEFAULT_FIELD_CODEC.forGetter(ModelAndTexture::asset)).apply(instance, ModelAndTexture::new));
    }
    
    public static <T> StreamCodec<RegistryFriendlyByteBuf, ModelAndTexture<T>> streamCodec(final StreamCodec<? super RegistryFriendlyByteBuf, T> modelCodec) {
        return (StreamCodec<RegistryFriendlyByteBuf, ModelAndTexture<T>>)StreamCodec.composite(modelCodec, ModelAndTexture::model, (StreamCodec<? super RegistryFriendlyByteBuf, ClientAsset.ResourceTexture>)ClientAsset.ResourceTexture.STREAM_CODEC, ModelAndTexture::asset, ModelAndTexture::new);
    }
}
