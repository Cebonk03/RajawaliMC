// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.world.phys.Vec3;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.Packet;

public abstract class ServerboundMovePlayerPacket implements Packet<ServerGamePacketListener>
{
    private static final int FLAG_ON_GROUND = 1;
    private static final int FLAG_HORIZONTAL_COLLISION = 2;
    public final double x;
    public final double y;
    public final double z;
    public final float yRot;
    public final float xRot;
    protected final boolean onGround;
    protected final boolean horizontalCollision;
    public final boolean hasPos;
    public final boolean hasRot;
    
    static int packFlags(final boolean onGround, final boolean horizontalCollision) {
        int i = 0;
        if (onGround) {
            i |= 0x1;
        }
        if (horizontalCollision) {
            i |= 0x2;
        }
        return i;
    }
    
    static boolean unpackOnGround(final int flags) {
        return (flags & 0x1) != 0x0;
    }
    
    static boolean unpackHorizontalCollision(final int flags) {
        return (flags & 0x2) != 0x0;
    }
    
    protected ServerboundMovePlayerPacket(final double x, final double y, final double z, final float yRot, final float xRot, final boolean onGround, final boolean horizontalCollision, final boolean hasPos, final boolean hasRot) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yRot = yRot;
        this.xRot = xRot;
        this.onGround = onGround;
        this.horizontalCollision = horizontalCollision;
        this.hasPos = hasPos;
        this.hasRot = hasRot;
    }
    
    @Override
    public abstract PacketType<? extends ServerboundMovePlayerPacket> type();
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleMovePlayer(this);
    }
    
    public double getX(final double defaultValue) {
        return this.hasPos ? this.x : defaultValue;
    }
    
    public double getY(final double defaultValue) {
        return this.hasPos ? this.y : defaultValue;
    }
    
    public double getZ(final double defaultValue) {
        return this.hasPos ? this.z : defaultValue;
    }
    
    public float getYRot(final float defaultValue) {
        return this.hasRot ? this.yRot : defaultValue;
    }
    
    public float getXRot(final float defaultValue) {
        return this.hasRot ? this.xRot : defaultValue;
    }
    
    public boolean isOnGround() {
        return this.onGround;
    }
    
    public boolean horizontalCollision() {
        return this.horizontalCollision;
    }
    
    public boolean hasPosition() {
        return this.hasPos;
    }
    
    public boolean hasRotation() {
        return this.hasRot;
    }
    
    public static class Pos extends ServerboundMovePlayerPacket
    {
        public static final StreamCodec<FriendlyByteBuf, Pos> STREAM_CODEC;
        
        public Pos(final Vec3 pos, final boolean onGround, final boolean horizontalCollision) {
            super(pos.x, pos.y, pos.z, 0.0f, 0.0f, onGround, horizontalCollision, true, false);
        }
        
        public Pos(final double x, final double y, final double z, final boolean onGround, final boolean horizontalCollision) {
            super(x, y, z, 0.0f, 0.0f, onGround, horizontalCollision, true, false);
        }
        
        private static Pos read(final FriendlyByteBuf buffer) {
            final double _double = buffer.readDouble();
            final double _double2 = buffer.readDouble();
            final double _double3 = buffer.readDouble();
            final short unsignedByte = buffer.readUnsignedByte();
            final boolean flag = ServerboundMovePlayerPacket.unpackOnGround(unsignedByte);
            final boolean flag2 = ServerboundMovePlayerPacket.unpackHorizontalCollision(unsignedByte);
            return new Pos(_double, _double2, _double3, flag, flag2);
        }
        
        private void write(final FriendlyByteBuf buffer) {
            buffer.writeDouble(super.x);
            buffer.writeDouble(super.y);
            buffer.writeDouble(super.z);
            buffer.writeByte(ServerboundMovePlayerPacket.packFlags(super.onGround, super.horizontalCollision));
        }
        
        @Override
        public PacketType<Pos> type() {
            return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_POS;
        }
        
        static {
            STREAM_CODEC = Packet.codec(Pos::write, Pos::read);
        }
    }
    
    public static class PosRot extends ServerboundMovePlayerPacket
    {
        public static final StreamCodec<FriendlyByteBuf, PosRot> STREAM_CODEC;
        
        public PosRot(final Vec3 pos, final float yRot, final float xRot, final boolean onGround, final boolean horizontalCollision) {
            super(pos.x, pos.y, pos.z, yRot, xRot, onGround, horizontalCollision, true, true);
        }
        
        public PosRot(final double x, final double y, final double z, final float yRot, final float xRot, final boolean onGround, final boolean horizontalCollision) {
            super(x, y, z, yRot, xRot, onGround, horizontalCollision, true, true);
        }
        
        private static PosRot read(final FriendlyByteBuf buffer) {
            final double _double = buffer.readDouble();
            final double _double2 = buffer.readDouble();
            final double _double3 = buffer.readDouble();
            final float _float = buffer.readFloat();
            final float _float2 = buffer.readFloat();
            final short unsignedByte = buffer.readUnsignedByte();
            final boolean flag = ServerboundMovePlayerPacket.unpackOnGround(unsignedByte);
            final boolean flag2 = ServerboundMovePlayerPacket.unpackHorizontalCollision(unsignedByte);
            return new PosRot(_double, _double2, _double3, _float, _float2, flag, flag2);
        }
        
        private void write(final FriendlyByteBuf buffer) {
            buffer.writeDouble(super.x);
            buffer.writeDouble(super.y);
            buffer.writeDouble(super.z);
            buffer.writeFloat(super.yRot);
            buffer.writeFloat(super.xRot);
            buffer.writeByte(ServerboundMovePlayerPacket.packFlags(super.onGround, super.horizontalCollision));
        }
        
        @Override
        public PacketType<PosRot> type() {
            return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_POS_ROT;
        }
        
        static {
            STREAM_CODEC = Packet.codec(PosRot::write, PosRot::read);
        }
    }
    
    public static class Rot extends ServerboundMovePlayerPacket
    {
        public static final StreamCodec<FriendlyByteBuf, Rot> STREAM_CODEC;
        
        public Rot(final float yRot, final float xRot, final boolean onGround, final boolean horizontalCollision) {
            super(0.0, 0.0, 0.0, yRot, xRot, onGround, horizontalCollision, false, true);
        }
        
        private static Rot read(final FriendlyByteBuf buffer) {
            final float _float = buffer.readFloat();
            final float _float2 = buffer.readFloat();
            final short unsignedByte = buffer.readUnsignedByte();
            final boolean flag = ServerboundMovePlayerPacket.unpackOnGround(unsignedByte);
            final boolean flag2 = ServerboundMovePlayerPacket.unpackHorizontalCollision(unsignedByte);
            return new Rot(_float, _float2, flag, flag2);
        }
        
        private void write(final FriendlyByteBuf buffer) {
            buffer.writeFloat(super.yRot);
            buffer.writeFloat(super.xRot);
            buffer.writeByte(ServerboundMovePlayerPacket.packFlags(super.onGround, super.horizontalCollision));
        }
        
        @Override
        public PacketType<Rot> type() {
            return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_ROT;
        }
        
        static {
            STREAM_CODEC = Packet.codec(Rot::write, Rot::read);
        }
    }
    
    public static class StatusOnly extends ServerboundMovePlayerPacket
    {
        public static final StreamCodec<FriendlyByteBuf, StatusOnly> STREAM_CODEC;
        
        public StatusOnly(final boolean onGround, final boolean horizontalCollision) {
            super(0.0, 0.0, 0.0, 0.0f, 0.0f, onGround, horizontalCollision, false, false);
        }
        
        private static StatusOnly read(final FriendlyByteBuf buffer) {
            final short unsignedByte = buffer.readUnsignedByte();
            final boolean flag = ServerboundMovePlayerPacket.unpackOnGround(unsignedByte);
            final boolean flag2 = ServerboundMovePlayerPacket.unpackHorizontalCollision(unsignedByte);
            return new StatusOnly(flag, flag2);
        }
        
        private void write(final FriendlyByteBuf buffer) {
            buffer.writeByte(ServerboundMovePlayerPacket.packFlags(super.onGround, super.horizontalCollision));
        }
        
        @Override
        public PacketType<StatusOnly> type() {
            return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_STATUS_ONLY;
        }
        
        static {
            STREAM_CODEC = Packet.codec(StatusOnly::write, StatusOnly::read);
        }
    }
}
