// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;

record DebugPoiInfo(BlockPos pos, Holder<PoiType> poiType, int freeTicketCount) {
    public static final StreamCodec<RegistryFriendlyByteBuf, DebugPoiInfo> STREAM_CODEC;
    
    public DebugPoiInfo(final PoiRecord _record) {
        this(_record.getPos(), _record.getPoiType(), _record.getFreeTickets());
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, BlockPos>)BlockPos.STREAM_CODEC, DebugPoiInfo::pos, (StreamCodec<? super RegistryFriendlyByteBuf, Holder<Object>>)ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<Object>>)Registries.POINT_OF_INTEREST_TYPE), DebugPoiInfo::poiType, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, DebugPoiInfo::freeTicketCount, DebugPoiInfo::new);
    }
}
