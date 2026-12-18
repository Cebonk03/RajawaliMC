// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.world.level.Level;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.Packet;

record ClientboundDamageEventPacket(int entityId, Holder<DamageType> sourceType, int sourceCauseId, int sourceDirectId, Optional<Vec3> sourcePosition) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundDamageEventPacket> STREAM_CODEC;
    
    public ClientboundDamageEventPacket(final Entity entity, final DamageSource damageSource) {
        this(entity.getId(), damageSource.typeHolder(), (damageSource.getEntity() != null) ? damageSource.getEntity().getId() : -1, (damageSource.getDirectEntity() != null) ? damageSource.getDirectEntity().getId() : -1, Optional.ofNullable(damageSource.sourcePositionRaw()));
    }
    
    private ClientboundDamageEventPacket(final RegistryFriendlyByteBuf buffer) {
        this(buffer.readVarInt(), DamageType.STREAM_CODEC.decode(buffer), readOptionalEntityId(buffer), readOptionalEntityId(buffer), buffer.readOptional(buffer1 -> new Vec3(buffer1.readDouble(), buffer1.readDouble(), buffer1.readDouble())));
    }
    
    private static void writeOptionalEntityId(final FriendlyByteBuf buffer, final int optionalEntityId) {
        buffer.writeVarInt(optionalEntityId + 1);
    }
    
    private static int readOptionalEntityId(final FriendlyByteBuf buffer) {
        return buffer.readVarInt() - 1;
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        DamageType.STREAM_CODEC.encode(buffer, this.sourceType);
        writeOptionalEntityId(buffer, this.sourceCauseId);
        writeOptionalEntityId(buffer, this.sourceDirectId);
        buffer.writeOptional(this.sourcePosition, (buffer1, vec3) -> {
            buffer1.writeDouble(vec3.x());
            buffer1.writeDouble(vec3.y());
            buffer1.writeDouble(vec3.z());
        });
    }
    
    @Override
    public PacketType<ClientboundDamageEventPacket> type() {
        return GamePacketTypes.CLIENTBOUND_DAMAGE_EVENT;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleDamageEvent(this);
    }
    
    public DamageSource getSource(final Level level) {
        if (this.sourcePosition.isPresent()) {
            return new DamageSource(this.sourceType, this.sourcePosition.get());
        }
        final Entity entity = level.getEntity(this.sourceCauseId);
        final Entity entity2 = level.getEntity(this.sourceDirectId);
        return new DamageSource(this.sourceType, entity2, entity);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundDamageEventPacket::write, ClientboundDamageEventPacket::new);
    }
}
