// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.saveddata.maps;

import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import net.minecraft.core.Holder;

record MapDecoration(Holder<MapDecorationType> type, byte x, byte y, byte rot, Optional<Component> name) {
    public static final StreamCodec<RegistryFriendlyByteBuf, MapDecoration> STREAM_CODEC;
    
    public MapDecoration {
        rot &= 0xF;
    }
    
    public Identifier getSpriteLocation() {
        return this.type.value().assetId();
    }
    
    public boolean renderOnFrame() {
        return this.type.value().showOnItemFrame();
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<MapDecorationType>>)MapDecorationType.STREAM_CODEC, MapDecoration::type, (StreamCodec<? super RegistryFriendlyByteBuf, Byte>)ByteBufCodecs.BYTE, MapDecoration::x, (StreamCodec<? super RegistryFriendlyByteBuf, Byte>)ByteBufCodecs.BYTE, MapDecoration::y, (StreamCodec<? super RegistryFriendlyByteBuf, Byte>)ByteBufCodecs.BYTE, MapDecoration::rot, (StreamCodec<? super RegistryFriendlyByteBuf, Optional<Component>>)ComponentSerialization.OPTIONAL_STREAM_CODEC, MapDecoration::name, MapDecoration::new);
    }
}
