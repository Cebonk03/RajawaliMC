// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.EitherHolder;

record ProvidesTrimMaterial(EitherHolder<TrimMaterial> material) {
    public static final Codec<ProvidesTrimMaterial> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ProvidesTrimMaterial> STREAM_CODEC;
    
    public ProvidesTrimMaterial(final Holder<TrimMaterial> material) {
        this(new EitherHolder<TrimMaterial>(material));
    }
    
    @Deprecated
    public ProvidesTrimMaterial(final ResourceKey<TrimMaterial> material) {
        this(new EitherHolder<TrimMaterial>(material));
    }
    
    public Optional<Holder<TrimMaterial>> unwrap(final HolderLookup.Provider registries) {
        return this.material.unwrap(registries);
    }
    
    static {
        CODEC = EitherHolder.codec(Registries.TRIM_MATERIAL, TrimMaterial.CODEC).xmap((Function<? super EitherHolder<TrimMaterial>, ? extends ProvidesTrimMaterial>)ProvidesTrimMaterial::new, (Function<? super ProvidesTrimMaterial, ? extends EitherHolder<TrimMaterial>>)ProvidesTrimMaterial::material);
        STREAM_CODEC = EitherHolder.streamCodec(Registries.TRIM_MATERIAL, TrimMaterial.STREAM_CODEC).map((Function<? super EitherHolder<TrimMaterial>, ? extends ProvidesTrimMaterial>)ProvidesTrimMaterial::new, (Function<? super ProvidesTrimMaterial, ? extends EitherHolder<TrimMaterial>>)ProvidesTrimMaterial::material);
    }
}
