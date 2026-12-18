// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.core.RegistryAccess;
import java.util.function.BiFunction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundBlockEntityDataPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundBlockEntityDataPacket> STREAM_CODEC;
    private final BlockPos pos;
    private final BlockEntityType<?> type;
    private final CompoundTag tag;
    
    public static ClientboundBlockEntityDataPacket create(final BlockEntity blockEntity, final BiFunction<BlockEntity, RegistryAccess, CompoundTag> dataGetter) {
        final RegistryAccess registryAccess = blockEntity.getLevel().registryAccess();
        return new ClientboundBlockEntityDataPacket(blockEntity.getBlockPos(), blockEntity.getType(), blockEntity.sanitizeSentNbt(dataGetter.apply(blockEntity, registryAccess)));
    }
    
    public static ClientboundBlockEntityDataPacket create(final BlockEntity blockEntity) {
        return create(blockEntity, BlockEntity::getUpdateTag);
    }
    
    public ClientboundBlockEntityDataPacket(final BlockPos pos, final BlockEntityType<?> type, final CompoundTag tag) {
        this.pos = pos;
        this.type = type;
        this.tag = tag;
    }
    
    @Override
    public PacketType<ClientboundBlockEntityDataPacket> type() {
        return GamePacketTypes.CLIENTBOUND_BLOCK_ENTITY_DATA;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleBlockEntityData(this);
    }
    
    public BlockPos getPos() {
        return this.pos;
    }
    
    public BlockEntityType<?> getType() {
        return this.type;
    }
    
    public CompoundTag getTag() {
        return this.tag;
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, BlockPos>)BlockPos.STREAM_CODEC, ClientboundBlockEntityDataPacket::getPos, (StreamCodec<? super RegistryFriendlyByteBuf, BlockEntityType>)ByteBufCodecs.registry((ResourceKey<? extends Registry<BlockEntityType>>)Registries.BLOCK_ENTITY_TYPE), ClientboundBlockEntityDataPacket::getType, (StreamCodec<? super RegistryFriendlyByteBuf, CompoundTag>)ByteBufCodecs.TRUSTED_COMPOUND_TAG, ClientboundBlockEntityDataPacket::getTag, ClientboundBlockEntityDataPacket::new);
    }
}
