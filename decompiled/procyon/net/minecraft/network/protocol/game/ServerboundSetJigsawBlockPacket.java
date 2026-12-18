// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundSetJigsawBlockPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundSetJigsawBlockPacket> STREAM_CODEC;
    private final BlockPos pos;
    private final Identifier name;
    private final Identifier target;
    private final Identifier pool;
    private final String finalState;
    private final JigsawBlockEntity.JointType joint;
    private final int selectionPriority;
    private final int placementPriority;
    
    public ServerboundSetJigsawBlockPacket(final BlockPos pos, final Identifier name, final Identifier target, final Identifier pool, final String finalState, final JigsawBlockEntity.JointType joint, final int selectionPriority, final int placementPriority) {
        this.pos = pos;
        this.name = name;
        this.target = target;
        this.pool = pool;
        this.finalState = finalState;
        this.joint = joint;
        this.selectionPriority = selectionPriority;
        this.placementPriority = placementPriority;
    }
    
    private ServerboundSetJigsawBlockPacket(final FriendlyByteBuf buffer) {
        this.pos = buffer.readBlockPos();
        this.name = buffer.readIdentifier();
        this.target = buffer.readIdentifier();
        this.pool = buffer.readIdentifier();
        this.finalState = buffer.readUtf();
        this.joint = JigsawBlockEntity.JointType.CODEC.byName(buffer.readUtf(), JigsawBlockEntity.JointType.ALIGNED);
        this.selectionPriority = buffer.readVarInt();
        this.placementPriority = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeBlockPos(this.pos);
        buffer.writeIdentifier(this.name);
        buffer.writeIdentifier(this.target);
        buffer.writeIdentifier(this.pool);
        buffer.writeUtf(this.finalState);
        buffer.writeUtf(this.joint.getSerializedName());
        buffer.writeVarInt(this.selectionPriority);
        buffer.writeVarInt(this.placementPriority);
    }
    
    @Override
    public PacketType<ServerboundSetJigsawBlockPacket> type() {
        return GamePacketTypes.SERVERBOUND_SET_JIGSAW_BLOCK;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleSetJigsawBlock(this);
    }
    
    public BlockPos getPos() {
        return this.pos;
    }
    
    public Identifier getName() {
        return this.name;
    }
    
    public Identifier getTarget() {
        return this.target;
    }
    
    public Identifier getPool() {
        return this.pool;
    }
    
    public String getFinalState() {
        return this.finalState;
    }
    
    public JigsawBlockEntity.JointType getJoint() {
        return this.joint;
    }
    
    public int getSelectionPriority() {
        return this.selectionPriority;
    }
    
    public int getPlacementPriority() {
        return this.placementPriority;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundSetJigsawBlockPacket::write, ServerboundSetJigsawBlockPacket::new);
    }
}
