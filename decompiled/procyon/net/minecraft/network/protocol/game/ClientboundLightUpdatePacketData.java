// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.core.SectionPos;
import net.minecraft.network.codec.StreamEncoder;
import java.util.Collection;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.LightLayer;
import com.google.common.collect.Lists;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.ChunkPos;
import java.util.List;
import java.util.BitSet;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class ClientboundLightUpdatePacketData
{
    private static final StreamCodec<ByteBuf, byte[]> DATA_LAYER_STREAM_CODEC;
    private final BitSet skyYMask;
    private final BitSet blockYMask;
    private final BitSet emptySkyYMask;
    private final BitSet emptyBlockYMask;
    private final List<byte[]> skyUpdates;
    private final List<byte[]> blockUpdates;
    
    public ClientboundLightUpdatePacketData(final ChunkPos chunkPos, final LevelLightEngine lightEngine, final BitSet skyLight, final BitSet blockLight) {
        this.skyYMask = new BitSet();
        this.blockYMask = new BitSet();
        this.emptySkyYMask = new BitSet();
        this.emptyBlockYMask = new BitSet();
        this.skyUpdates = (List<byte[]>)Lists.newArrayList();
        this.blockUpdates = (List<byte[]>)Lists.newArrayList();
        for (int i = 0; i < lightEngine.getLightSectionCount(); ++i) {
            if (skyLight == null || skyLight.get(i)) {
                this.prepareSectionData(chunkPos, lightEngine, LightLayer.SKY, i, this.skyYMask, this.emptySkyYMask, this.skyUpdates);
            }
            if (blockLight == null || blockLight.get(i)) {
                this.prepareSectionData(chunkPos, lightEngine, LightLayer.BLOCK, i, this.blockYMask, this.emptyBlockYMask, this.blockUpdates);
            }
        }
    }
    
    public ClientboundLightUpdatePacketData(final FriendlyByteBuf buffer, final int x, final int z) {
        this.skyYMask = buffer.readBitSet();
        this.blockYMask = buffer.readBitSet();
        this.emptySkyYMask = buffer.readBitSet();
        this.emptyBlockYMask = buffer.readBitSet();
        this.skyUpdates = buffer.readList(ClientboundLightUpdatePacketData.DATA_LAYER_STREAM_CODEC);
        this.blockUpdates = buffer.readList(ClientboundLightUpdatePacketData.DATA_LAYER_STREAM_CODEC);
    }
    
    public void write(final FriendlyByteBuf buffer) {
        buffer.writeBitSet(this.skyYMask);
        buffer.writeBitSet(this.blockYMask);
        buffer.writeBitSet(this.emptySkyYMask);
        buffer.writeBitSet(this.emptyBlockYMask);
        buffer.writeCollection(this.skyUpdates, ClientboundLightUpdatePacketData.DATA_LAYER_STREAM_CODEC);
        buffer.writeCollection(this.blockUpdates, ClientboundLightUpdatePacketData.DATA_LAYER_STREAM_CODEC);
    }
    
    private void prepareSectionData(final ChunkPos chunkPos, final LevelLightEngine levelLightEngine, final LightLayer lightLayer, final int index, final BitSet skyLight, final BitSet blockLight, final List<byte[]> updates) {
        final DataLayer dataLayerData = levelLightEngine.getLayerListener(lightLayer).getDataLayerData(SectionPos.of(chunkPos, levelLightEngine.getMinLightSection() + index));
        if (dataLayerData != null) {
            if (dataLayerData.isEmpty()) {
                blockLight.set(index);
            }
            else {
                skyLight.set(index);
                updates.add(dataLayerData.copy().getData());
            }
        }
    }
    
    public BitSet getSkyYMask() {
        return this.skyYMask;
    }
    
    public BitSet getEmptySkyYMask() {
        return this.emptySkyYMask;
    }
    
    public List<byte[]> getSkyUpdates() {
        return this.skyUpdates;
    }
    
    public BitSet getBlockYMask() {
        return this.blockYMask;
    }
    
    public BitSet getEmptyBlockYMask() {
        return this.emptyBlockYMask;
    }
    
    public List<byte[]> getBlockUpdates() {
        return this.blockUpdates;
    }
    
    static {
        DATA_LAYER_STREAM_CODEC = ByteBufCodecs.byteArray(2048);
    }
}
