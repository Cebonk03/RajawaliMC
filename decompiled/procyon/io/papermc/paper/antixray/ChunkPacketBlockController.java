// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.antixray;

import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public class ChunkPacketBlockController
{
    public static final ChunkPacketBlockController NO_OPERATION_INSTANCE;
    
    protected ChunkPacketBlockController() {
    }
    
    public BlockState[] getPresetBlockStates(final Level level, final ChunkPos chunkPos, final int chunkSectionY) {
        return null;
    }
    
    public boolean shouldModify(final ServerPlayer player, final LevelChunk chunk) {
        return false;
    }
    
    public ChunkPacketInfo<BlockState> getChunkPacketInfo(final ClientboundLevelChunkWithLightPacket chunkPacket, final LevelChunk chunk) {
        return null;
    }
    
    public void modifyBlocks(final ClientboundLevelChunkWithLightPacket chunkPacket, final ChunkPacketInfo<BlockState> chunkPacketInfo) {
        chunkPacket.setReady(true);
    }
    
    public void onBlockChange(final Level level, final BlockPos blockPos, final BlockState newBlockState, final BlockState oldBlockState, @Block.UpdateFlags final int flags, final int maxUpdateDepth) {
    }
    
    public void onPlayerLeftClickBlock(final ServerPlayerGameMode serverPlayerGameMode, final BlockPos blockPos, final ServerboundPlayerActionPacket.Action action, final Direction direction, final int worldHeight, final int sequence) {
    }
    
    static {
        NO_OPERATION_INSTANCE = new ChunkPacketBlockController();
    }
}
