// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.PacketListener;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.Packet;

public abstract class ClientboundMoveEntityPacket implements Packet<ClientGamePacketListener>
{
    protected final int entityId;
    protected final short xa;
    protected final short ya;
    protected final short za;
    protected final byte yRot;
    protected final byte xRot;
    protected final boolean onGround;
    protected final boolean hasRot;
    protected final boolean hasPos;
    
    protected ClientboundMoveEntityPacket(final int entityId, final short xa, final short ya, final short za, final byte yRot, final byte xRot, final boolean onGround, final boolean hasRot, final boolean hasPos) {
        this.entityId = entityId;
        this.xa = xa;
        this.ya = ya;
        this.za = za;
        this.yRot = yRot;
        this.xRot = xRot;
        this.onGround = onGround;
        this.hasRot = hasRot;
        this.hasPos = hasPos;
    }
    
    @Override
    public abstract PacketType<? extends ClientboundMoveEntityPacket> type();
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleMoveEntity(this);
    }
    
    @Override
    public String toString() {
        return "Entity_" + super.toString();
    }
    
    public Entity getEntity(final Level level) {
        return level.getEntity(this.entityId);
    }
    
    public short getXa() {
        return this.xa;
    }
    
    public short getYa() {
        return this.ya;
    }
    
    public short getZa() {
        return this.za;
    }
    
    public float getYRot() {
        return Mth.unpackDegrees(this.yRot);
    }
    
    public float getXRot() {
        return Mth.unpackDegrees(this.xRot);
    }
    
    public boolean hasRotation() {
        return this.hasRot;
    }
    
    public boolean hasPosition() {
        return this.hasPos;
    }
    
    public boolean isOnGround() {
        return this.onGround;
    }
    
    public static class Pos extends ClientboundMoveEntityPacket
    {
        public static final StreamCodec<FriendlyByteBuf, Pos> STREAM_CODEC;
        
        public Pos(final int entityId, final short xa, final short ya, final short za, final boolean onGround) {
            super(entityId, xa, ya, za, (byte)0, (byte)0, onGround, false, true);
        }
        
        private static Pos read(final FriendlyByteBuf buffer) {
            final int varInt = buffer.readVarInt();
            final short _short = buffer.readShort();
            final short _short2 = buffer.readShort();
            final short _short3 = buffer.readShort();
            final boolean _boolean = buffer.readBoolean();
            return new Pos(varInt, _short, _short2, _short3, _boolean);
        }
        
        private void write(final FriendlyByteBuf buffer) {
            buffer.writeVarInt(super.entityId);
            buffer.writeShort(super.xa);
            buffer.writeShort(super.ya);
            buffer.writeShort(super.za);
            buffer.writeBoolean(super.onGround);
        }
        
        @Override
        public PacketType<Pos> type() {
            return GamePacketTypes.CLIENTBOUND_MOVE_ENTITY_POS;
        }
        
        static {
            STREAM_CODEC = Packet.codec(Pos::write, Pos::read);
        }
    }
    
    public static class PosRot extends ClientboundMoveEntityPacket
    {
        public static final StreamCodec<FriendlyByteBuf, PosRot> STREAM_CODEC;
        
        public PosRot(final int entityId, final short xa, final short ya, final short za, final byte yRot, final byte xRot, final boolean onGround) {
            super(entityId, xa, ya, za, yRot, xRot, onGround, true, true);
        }
        
        private static PosRot read(final FriendlyByteBuf buffer) {
            final int varInt = buffer.readVarInt();
            final short _short = buffer.readShort();
            final short _short2 = buffer.readShort();
            final short _short3 = buffer.readShort();
            final byte _byte = buffer.readByte();
            final byte _byte2 = buffer.readByte();
            final boolean _boolean = buffer.readBoolean();
            return new PosRot(varInt, _short, _short2, _short3, _byte, _byte2, _boolean);
        }
        
        private void write(final FriendlyByteBuf buffer) {
            buffer.writeVarInt(super.entityId);
            buffer.writeShort(super.xa);
            buffer.writeShort(super.ya);
            buffer.writeShort(super.za);
            buffer.writeByte(super.yRot);
            buffer.writeByte(super.xRot);
            buffer.writeBoolean(super.onGround);
        }
        
        @Override
        public PacketType<PosRot> type() {
            return GamePacketTypes.CLIENTBOUND_MOVE_ENTITY_POS_ROT;
        }
        
        static {
            STREAM_CODEC = Packet.codec(PosRot::write, PosRot::read);
        }
    }
    
    public static class Rot extends ClientboundMoveEntityPacket
    {
        public static final StreamCodec<FriendlyByteBuf, Rot> STREAM_CODEC;
        
        public Rot(final int entityId, final byte yRot, final byte xRot, final boolean onGround) {
            super(entityId, (short)0, (short)0, (short)0, yRot, xRot, onGround, true, false);
        }
        
        private static Rot read(final FriendlyByteBuf buffer) {
            final int varInt = buffer.readVarInt();
            final byte _byte = buffer.readByte();
            final byte _byte2 = buffer.readByte();
            final boolean _boolean = buffer.readBoolean();
            return new Rot(varInt, _byte, _byte2, _boolean);
        }
        
        private void write(final FriendlyByteBuf buffer) {
            buffer.writeVarInt(super.entityId);
            buffer.writeByte(super.yRot);
            buffer.writeByte(super.xRot);
            buffer.writeBoolean(super.onGround);
        }
        
        @Override
        public PacketType<Rot> type() {
            return GamePacketTypes.CLIENTBOUND_MOVE_ENTITY_ROT;
        }
        
        static {
            STREAM_CODEC = Packet.codec(Rot::write, Rot::read);
        }
    }
}
