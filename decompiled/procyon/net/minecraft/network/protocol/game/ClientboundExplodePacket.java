// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.util.random.WeightedList;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import java.util.Optional;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.Packet;

record ClientboundExplodePacket(Vec3 center, float radius, int blockCount, Optional<Vec3> playerKnockback, ParticleOptions explosionParticle, Holder<SoundEvent> explosionSound, WeightedList<ExplosionParticleInfo> blockParticles) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundExplodePacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundExplodePacket> type() {
        return GamePacketTypes.CLIENTBOUND_EXPLODE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleExplosion(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Vec3>)Vec3.STREAM_CODEC, ClientboundExplodePacket::center, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ClientboundExplodePacket::radius, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.INT, ClientboundExplodePacket::blockCount, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)Vec3.STREAM_CODEC.apply(ByteBufCodecs::optional), ClientboundExplodePacket::playerKnockback, (StreamCodec<? super RegistryFriendlyByteBuf, ParticleOptions>)ParticleTypes.STREAM_CODEC, ClientboundExplodePacket::explosionParticle, (StreamCodec<? super RegistryFriendlyByteBuf, Holder<SoundEvent>>)SoundEvent.STREAM_CODEC, ClientboundExplodePacket::explosionSound, (StreamCodec<? super RegistryFriendlyByteBuf, WeightedList<ExplosionParticleInfo>>)WeightedList.streamCodec((StreamCodec<? super B, ExplosionParticleInfo>)ExplosionParticleInfo.STREAM_CODEC), ClientboundExplodePacket::blockParticles, ClientboundExplodePacket::new);
    }
}
