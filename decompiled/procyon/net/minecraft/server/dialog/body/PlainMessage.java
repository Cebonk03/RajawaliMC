// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.body;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;

record PlainMessage(Component contents, int width) implements DialogBody {
    public static final int DEFAULT_WIDTH = 200;
    public static final MapCodec<PlainMessage> MAP_CODEC;
    public static final Codec<PlainMessage> CODEC;
    
    @Override
    public MapCodec<PlainMessage> mapCodec() {
        return PlainMessage.MAP_CODEC;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ComponentSerialization.CODEC.fieldOf("contents").forGetter(PlainMessage::contents), Dialog.WIDTH_CODEC.optionalFieldOf("width", 200).forGetter(PlainMessage::width)).apply(instance, PlainMessage::new));
        CODEC = Codec.withAlternative(PlainMessage.MAP_CODEC.codec(), ComponentSerialization.CODEC, component -> new PlainMessage(component, 200));
    }
}
