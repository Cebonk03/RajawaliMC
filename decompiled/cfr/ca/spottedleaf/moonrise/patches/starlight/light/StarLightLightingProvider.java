/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.starlight.light;

import ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;

public interface StarLightLightingProvider {
    public StarLightInterface starlight$getLightEngine();

    public void starlight$clientUpdateLight(LightLayer var1, SectionPos var2, DataLayer var3, boolean var4);

    public void starlight$clientRemoveLightData(ChunkPos var1);

    public void starlight$clientChunkLoad(ChunkPos var1, LevelChunk var2);

    default public int starlight$serverRelightChunks(Collection<ChunkPos> chunks, Consumer<ChunkPos> chunkLightCallback, IntConsumer onComplete) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }
}

