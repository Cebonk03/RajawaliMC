// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.minecraft.world.level.TicketStorage;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;

public class SimulationChunkTracker extends ChunkTracker
{
    public static final int MAX_LEVEL = 33;
    protected final Long2ByteMap chunks;
    private final TicketStorage ticketStorage;
    
    public SimulationChunkTracker(final TicketStorage ticketStorage) {
        super(34, 16, 256);
        this.chunks = new Long2ByteOpenHashMap();
        (this.ticketStorage = ticketStorage).setSimulationChunkUpdatedListener(this::update);
        this.chunks.defaultReturnValue((byte)33);
    }
    
    @Override
    protected int getLevelFromSource(final long pos) {
        return this.ticketStorage.getTicketLevelAt(pos, true);
    }
    
    public int getLevel(final ChunkPos chunkPos) {
        return this.getLevel(chunkPos.toLong());
    }
    
    @Override
    protected int getLevel(final long chunkPos) {
        return this.chunks.get(chunkPos);
    }
    
    @Override
    protected void setLevel(final long chunkPos, final int level) {
        if (level >= 33) {
            this.chunks.remove(chunkPos);
        }
        else {
            this.chunks.put(chunkPos, (byte)level);
        }
    }
    
    public void runAllUpdates() {
        this.runUpdates(Integer.MAX_VALUE);
    }
}
