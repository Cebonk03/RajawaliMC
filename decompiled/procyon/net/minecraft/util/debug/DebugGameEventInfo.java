// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;

record DebugGameEventInfo(Holder<GameEvent> event, Vec3 pos) {
    public static final StreamCodec<RegistryFriendlyByteBuf, DebugGameEventInfo> STREAM_CODEC;
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<Object>>)ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<Object>>)Registries.GAME_EVENT), DebugGameEventInfo::event, (StreamCodec<? super RegistryFriendlyByteBuf, Vec3>)Vec3.STREAM_CODEC, DebugGameEventInfo::pos, DebugGameEventInfo::new);
    }
}
