// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.antixray;

import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;

public class ChunkPacketInfo<T>
{
    private final ClientboundLevelChunkWithLightPacket chunkPacket;
    private final LevelChunk chunk;
    private final int[] bits;
    private final Object[] palettes;
    private final int[] indexes;
    private final Object[][] presetValues;
    private byte[] buffer;
    
    public ChunkPacketInfo(final ClientboundLevelChunkWithLightPacket chunkPacket, final LevelChunk chunk) {
        this.chunkPacket = chunkPacket;
        this.chunk = chunk;
        final int sections = chunk.getSectionsCount();
        this.bits = new int[sections];
        this.palettes = new Object[sections];
        this.indexes = new int[sections];
        this.presetValues = new Object[sections][];
    }
    
    public ClientboundLevelChunkWithLightPacket getChunkPacket() {
        return this.chunkPacket;
    }
    
    public LevelChunk getChunk() {
        return this.chunk;
    }
    
    public byte[] getBuffer() {
        return this.buffer;
    }
    
    public void setBuffer(final byte[] buffer) {
        this.buffer = buffer;
    }
    
    public int getBits(final int chunkSectionIndex) {
        return this.bits[chunkSectionIndex];
    }
    
    public void setBits(final int chunkSectionIndex, final int bits) {
        this.bits[chunkSectionIndex] = bits;
    }
    
    public Palette<T> getPalette(final int chunkSectionIndex) {
        return (Palette)this.palettes[chunkSectionIndex];
    }
    
    public void setPalette(final int chunkSectionIndex, final Palette<T> palette) {
        this.palettes[chunkSectionIndex] = palette;
    }
    
    public int getIndex(final int chunkSectionIndex) {
        return this.indexes[chunkSectionIndex];
    }
    
    public void setIndex(final int chunkSectionIndex, final int index) {
        this.indexes[chunkSectionIndex] = index;
    }
    
    public T[] getPresetValues(final int chunkSectionIndex) {
        return (T[])this.presetValues[chunkSectionIndex];
    }
    
    public void setPresetValues(final int chunkSectionIndex, final T[] presetValues) {
        this.presetValues[chunkSectionIndex] = presetValues;
    }
    
    public boolean isWritten(final int chunkSectionIndex) {
        return this.bits[chunkSectionIndex] != 0;
    }
}
