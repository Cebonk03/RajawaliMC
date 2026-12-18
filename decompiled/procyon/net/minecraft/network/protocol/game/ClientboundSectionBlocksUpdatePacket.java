// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.core.BlockPos;
import java.util.function.BiConsumer;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.block.Block;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.ShortIterator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunkSection;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSectionBlocksUpdatePacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSectionBlocksUpdatePacket> STREAM_CODEC;
    private static final int POS_IN_SECTION_BITS = 12;
    private final SectionPos sectionPos;
    private final short[] positions;
    private final BlockState[] states;
    
    public ClientboundSectionBlocksUpdatePacket(final SectionPos sectionPos, final ShortSet positions, final LevelChunkSection section) {
        this.sectionPos = sectionPos;
        final int size = positions.size();
        this.positions = new short[size];
        this.states = new BlockState[size];
        int i = 0;
        for (final short s : positions) {
            this.positions[i] = s;
            this.states[i] = ((section != null) ? section.getBlockState(SectionPos.sectionRelativeX(s), SectionPos.sectionRelativeY(s), SectionPos.sectionRelativeZ(s)) : Blocks.AIR.defaultBlockState());
            ++i;
        }
    }
    
    public ClientboundSectionBlocksUpdatePacket(final SectionPos sectionposition, final ShortSet shortset, final BlockState[] states) {
        this.sectionPos = sectionposition;
        this.positions = shortset.toShortArray();
        this.states = states;
    }
    
    public ClientboundSectionBlocksUpdatePacket(final SectionPos sectionPos, final Short2ObjectMap<BlockState> blockChanges) {
        this.sectionPos = sectionPos;
        this.positions = blockChanges.keySet().toShortArray();
        this.states = blockChanges.values().toArray(new BlockState[0]);
    }
    
    private ClientboundSectionBlocksUpdatePacket(final FriendlyByteBuf buffer) {
        this.sectionPos = SectionPos.STREAM_CODEC.decode(buffer);
        final int varInt = buffer.readVarInt();
        this.positions = new short[varInt];
        this.states = new BlockState[varInt];
        for (int i = 0; i < varInt; ++i) {
            final long varLong = buffer.readVarLong();
            this.positions[i] = (short)(varLong & 0xFFFL);
            this.states[i] = Block.BLOCK_STATE_REGISTRY.byId((int)(varLong >>> 12));
        }
    }
    
    private void write(final FriendlyByteBuf buffer) {
        SectionPos.STREAM_CODEC.encode(buffer, this.sectionPos);
        buffer.writeVarInt(this.positions.length);
        for (int i = 0; i < this.positions.length; ++i) {
            buffer.writeVarLong((long)Block.getId(this.states[i]) << 12 | (long)this.positions[i]);
        }
    }
    
    @Override
    public PacketType<ClientboundSectionBlocksUpdatePacket> type() {
        return GamePacketTypes.CLIENTBOUND_SECTION_BLOCKS_UPDATE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleChunkBlocksUpdate(this);
    }
    
    public void runUpdates(final BiConsumer<BlockPos, BlockState> consumer) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < this.positions.length; ++i) {
            final short s = this.positions[i];
            mutableBlockPos.set(this.sectionPos.relativeToBlockX(s), this.sectionPos.relativeToBlockY(s), this.sectionPos.relativeToBlockZ(s));
            consumer.accept(mutableBlockPos, this.states[i]);
        }
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSectionBlocksUpdatePacket::write, ClientboundSectionBlocksUpdatePacket::new);
    }
}
