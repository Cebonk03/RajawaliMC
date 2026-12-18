// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.body;

import net.minecraft.util.ExtraCodecs;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;
import java.util.List;
import com.mojang.serialization.Codec;

public interface DialogBody
{
    public static final Codec<DialogBody> DIALOG_BODY_CODEC = BuiltInRegistries.DIALOG_BODY_TYPE.byNameCodec().dispatch((Function<? super DialogBody, ? extends MapCodec<? extends DialogBody>>)DialogBody::mapCodec, mapCodec -> mapCodec);
    public static final Codec<List<DialogBody>> COMPACT_LIST_CODEC = ExtraCodecs.compactListCodec(DialogBody.DIALOG_BODY_CODEC);
    
    MapCodec<? extends DialogBody> mapCodec();
}
