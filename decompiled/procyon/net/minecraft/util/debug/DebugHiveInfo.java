// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.Block;

record DebugHiveInfo(Block type, int occupantCount, int honeyLevel, boolean sedated) {
    public static final StreamCodec<RegistryFriendlyByteBuf, DebugHiveInfo> STREAM_CODEC;
    
    public static DebugHiveInfo pack(final BeehiveBlockEntity blockEntity) {
        return new DebugHiveInfo(blockEntity.getBlockState().getBlock(), blockEntity.getOccupantCount(), BeehiveBlockEntity.getHoneyLevel(blockEntity.getBlockState()), blockEntity.isSedated());
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Block>)ByteBufCodecs.registry((ResourceKey<? extends Registry<Block>>)Registries.BLOCK), DebugHiveInfo::type, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, DebugHiveInfo::occupantCount, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, DebugHiveInfo::honeyLevel, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, DebugHiveInfo::sedated, DebugHiveInfo::new);
    }
}
