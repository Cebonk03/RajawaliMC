// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface;
import net.minecraft.world.level.LevelHeightAccessor;
import ca.spottedleaf.moonrise.patches.starlight.light.StarLightLightingProvider;

public class LevelLightEngine implements LightEventListener, StarLightLightingProvider
{
    public static final int LIGHT_SECTION_PADDING = 1;
    public static final LevelLightEngine EMPTY;
    protected final LevelHeightAccessor levelHeightAccessor;
    protected final StarLightInterface lightEngine;
    
    @Override
    public final StarLightInterface starlight$getLightEngine() {
        return this.lightEngine;
    }
    
    @Override
    public void starlight$clientUpdateLight(final LightLayer lightType, final SectionPos pos, final DataLayer nibble, final boolean trustEdges) {
        throw new IllegalStateException("This hook is for the CLIENT ONLY");
    }
    
    @Override
    public void starlight$clientRemoveLightData(final ChunkPos chunkPos) {
        throw new IllegalStateException("This hook is for the CLIENT ONLY");
    }
    
    @Override
    public void starlight$clientChunkLoad(final ChunkPos pos, final LevelChunk chunk) {
        throw new IllegalStateException("This hook is for the CLIENT ONLY");
    }
    
    public LevelLightEngine(final LightChunkGetter lightChunkGetter, final boolean blockLight, final boolean skyLight) {
        this.levelHeightAccessor = lightChunkGetter.getLevel();
        if (lightChunkGetter.getLevel() instanceof Level) {
            this.lightEngine = new StarLightInterface(lightChunkGetter, skyLight, blockLight, this);
        }
        else {
            this.lightEngine = new StarLightInterface(null, skyLight, blockLight, this);
        }
    }
    
    private LevelLightEngine() {
        this.levelHeightAccessor = LevelHeightAccessor.create(0, 0);
        this.lightEngine = new StarLightInterface(null, false, false, this);
    }
    
    @Override
    public void checkBlock(final BlockPos pos) {
        this.lightEngine.blockChange(pos.immutable());
    }
    
    @Override
    public boolean hasLightWork() {
        return this.lightEngine.hasUpdates();
    }
    
    @Override
    public int runLightUpdates() {
        final boolean hadUpdates = this.hasLightWork();
        this.lightEngine.propagateChanges();
        return hadUpdates ? 1 : 0;
    }
    
    @Override
    public void updateSectionStatus(final SectionPos pos, final boolean isEmpty) {
        this.lightEngine.sectionChange(pos, isEmpty);
    }
    
    @Override
    public void setLightEnabled(final ChunkPos chunkPos, final boolean lightEnabled) {
    }
    
    @Override
    public void propagateLightSources(final ChunkPos chunkPos) {
    }
    
    public LayerLightEventListener getLayerListener(final LightLayer lightLayer) {
        return (lightLayer == LightLayer.BLOCK) ? this.lightEngine.getBlockReader() : this.lightEngine.getSkyReader();
    }
    
    public String getDebugData(final LightLayer lightLayer, final SectionPos sectionPos) {
        return "n/a";
    }
    
    public LayerLightSectionStorage.SectionType getDebugSectionType(final LightLayer lightLayer, final SectionPos sectionPos) {
        throw new UnsupportedOperationException();
    }
    
    public void queueSectionData(final LightLayer lightLayer, final SectionPos sectionPos, final DataLayer dataLayer) {
    }
    
    public void retainData(final ChunkPos pos, final boolean retain) {
    }
    
    public int getRawBrightness(final BlockPos pos, final int amount) {
        return this.lightEngine.getRawBrightness(pos, amount);
    }
    
    public boolean lightOnInColumn(final long columnPos) {
        throw new UnsupportedOperationException();
    }
    
    public int getLightSectionCount() {
        return this.levelHeightAccessor.getSectionsCount() + 2;
    }
    
    public int getMinLightSection() {
        return this.levelHeightAccessor.getMinSectionY() - 1;
    }
    
    public int getMaxLightSection() {
        return this.getMinLightSection() + this.getLightSectionCount();
    }
    
    static {
        EMPTY = new LevelLightEngine();
    }
}
