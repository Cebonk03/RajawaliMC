// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundUpdateMobEffectPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateMobEffectPacket> STREAM_CODEC;
    private static final int FLAG_AMBIENT = 1;
    private static final int FLAG_VISIBLE = 2;
    private static final int FLAG_SHOW_ICON = 4;
    private static final int FLAG_BLEND = 8;
    private final int entityId;
    private final Holder<MobEffect> effect;
    private final int effectAmplifier;
    private final int effectDurationTicks;
    private final byte flags;
    
    public ClientboundUpdateMobEffectPacket(final int entityId, final MobEffectInstance effect, final boolean blend) {
        this.entityId = entityId;
        this.effect = effect.getEffect();
        this.effectAmplifier = effect.getAmplifier();
        this.effectDurationTicks = effect.getDuration();
        byte b = 0;
        if (effect.isAmbient()) {
            b |= 0x1;
        }
        if (effect.isVisible()) {
            b |= 0x2;
        }
        if (effect.showIcon()) {
            b |= 0x4;
        }
        if (blend) {
            b |= 0x8;
        }
        this.flags = b;
    }
    
    private ClientboundUpdateMobEffectPacket(final RegistryFriendlyByteBuf buffer) {
        this.entityId = buffer.readVarInt();
        this.effect = MobEffect.STREAM_CODEC.decode(buffer);
        this.effectAmplifier = buffer.readVarInt();
        this.effectDurationTicks = buffer.readVarInt();
        this.flags = buffer.readByte();
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        MobEffect.STREAM_CODEC.encode(buffer, this.effect);
        buffer.writeVarInt(this.effectAmplifier);
        buffer.writeVarInt(this.effectDurationTicks);
        buffer.writeByte(this.flags);
    }
    
    @Override
    public PacketType<ClientboundUpdateMobEffectPacket> type() {
        return GamePacketTypes.CLIENTBOUND_UPDATE_MOB_EFFECT;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleUpdateMobEffect(this);
    }
    
    public int getEntityId() {
        return this.entityId;
    }
    
    public Holder<MobEffect> getEffect() {
        return this.effect;
    }
    
    public int getEffectAmplifier() {
        return this.effectAmplifier;
    }
    
    public int getEffectDurationTicks() {
        return this.effectDurationTicks;
    }
    
    public boolean isEffectVisible() {
        return (this.flags & 0x2) != 0x0;
    }
    
    public boolean isEffectAmbient() {
        return (this.flags & 0x1) != 0x0;
    }
    
    public boolean effectShowsIcon() {
        return (this.flags & 0x4) != 0x0;
    }
    
    public boolean shouldBlend() {
        return (this.flags & 0x8) != 0x0;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundUpdateMobEffectPacket::write, ClientboundUpdateMobEffectPacket::new);
    }
}
