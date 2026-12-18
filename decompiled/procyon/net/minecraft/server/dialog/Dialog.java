// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.server.dialog.action.Action;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public interface Dialog
{
    public static final Codec<Integer> WIDTH_CODEC = ExtraCodecs.intRange(1, 1024);
    public static final Codec<Dialog> DIRECT_CODEC = BuiltInRegistries.DIALOG_TYPE.byNameCodec().dispatch((Function<? super Dialog, ? extends MapCodec<? extends Dialog>>)Dialog::codec, mapCodec -> mapCodec);
    public static final Codec<Holder<Dialog>> CODEC = RegistryFileCodec.create(Registries.DIALOG, Dialog.DIRECT_CODEC);
    public static final Codec<HolderSet<Dialog>> LIST_CODEC = RegistryCodecs.homogeneousList(Registries.DIALOG, Dialog.DIRECT_CODEC);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Dialog>> STREAM_CODEC = ByteBufCodecs.holder(Registries.DIALOG, (StreamCodec<? super RegistryFriendlyByteBuf, Dialog>)ByteBufCodecs.fromCodecWithRegistriesTrusted((Codec<T>)Dialog.DIRECT_CODEC));
    public static final StreamCodec<ByteBuf, Dialog> CONTEXT_FREE_STREAM_CODEC = ByteBufCodecs.fromCodecTrusted(Dialog.DIRECT_CODEC);
    
    CommonDialogData common();
    
    MapCodec<? extends Dialog> codec();
    
    Optional<Action> onCancel();
}
