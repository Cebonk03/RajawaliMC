// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import java.util.Collection;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;

public class StructurePlaceSettings
{
    private Mirror mirror;
    private Rotation rotation;
    private BlockPos rotationPivot;
    private boolean ignoreEntities;
    private BoundingBox boundingBox;
    private LiquidSettings liquidSettings;
    private RandomSource random;
    public int palette;
    private final List<StructureProcessor> processors;
    private boolean knownShape;
    private boolean finalizeEntities;
    
    public StructurePlaceSettings() {
        this.mirror = Mirror.NONE;
        this.rotation = Rotation.NONE;
        this.rotationPivot = BlockPos.ZERO;
        this.liquidSettings = LiquidSettings.APPLY_WATERLOGGING;
        this.palette = -1;
        this.processors = (List<StructureProcessor>)Lists.newArrayList();
    }
    
    public StructurePlaceSettings copy() {
        final StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings();
        structurePlaceSettings.mirror = this.mirror;
        structurePlaceSettings.rotation = this.rotation;
        structurePlaceSettings.rotationPivot = this.rotationPivot;
        structurePlaceSettings.ignoreEntities = this.ignoreEntities;
        structurePlaceSettings.boundingBox = this.boundingBox;
        structurePlaceSettings.liquidSettings = this.liquidSettings;
        structurePlaceSettings.random = this.random;
        structurePlaceSettings.palette = this.palette;
        structurePlaceSettings.processors.addAll(this.processors);
        structurePlaceSettings.knownShape = this.knownShape;
        structurePlaceSettings.finalizeEntities = this.finalizeEntities;
        return structurePlaceSettings;
    }
    
    public StructurePlaceSettings setMirror(final Mirror mirror) {
        this.mirror = mirror;
        return this;
    }
    
    public StructurePlaceSettings setRotation(final Rotation rotation) {
        this.rotation = rotation;
        return this;
    }
    
    public StructurePlaceSettings setRotationPivot(final BlockPos rotationPivot) {
        this.rotationPivot = rotationPivot;
        return this;
    }
    
    public StructurePlaceSettings setIgnoreEntities(final boolean ignoreEntities) {
        this.ignoreEntities = ignoreEntities;
        return this;
    }
    
    public StructurePlaceSettings setBoundingBox(final BoundingBox boundingBox) {
        this.boundingBox = boundingBox;
        return this;
    }
    
    public StructurePlaceSettings setRandom(final RandomSource random) {
        this.random = random;
        return this;
    }
    
    public StructurePlaceSettings setLiquidSettings(final LiquidSettings liquidSettings) {
        this.liquidSettings = liquidSettings;
        return this;
    }
    
    public StructurePlaceSettings setKnownShape(final boolean knownShape) {
        this.knownShape = knownShape;
        return this;
    }
    
    public StructurePlaceSettings clearProcessors() {
        this.processors.clear();
        return this;
    }
    
    public StructurePlaceSettings addProcessor(final StructureProcessor processor) {
        this.processors.add(processor);
        return this;
    }
    
    public StructurePlaceSettings popProcessor(final StructureProcessor processor) {
        this.processors.remove(processor);
        return this;
    }
    
    public Mirror getMirror() {
        return this.mirror;
    }
    
    public Rotation getRotation() {
        return this.rotation;
    }
    
    public BlockPos getRotationPivot() {
        return this.rotationPivot;
    }
    
    public RandomSource getRandom(final BlockPos seedPos) {
        if (this.random != null) {
            return this.random;
        }
        return (seedPos == null) ? RandomSource.create(Util.getMillis()) : RandomSource.create(Mth.getSeed(seedPos));
    }
    
    public boolean isIgnoreEntities() {
        return this.ignoreEntities;
    }
    
    public BoundingBox getBoundingBox() {
        return this.boundingBox;
    }
    
    public boolean getKnownShape() {
        return this.knownShape;
    }
    
    public List<StructureProcessor> getProcessors() {
        return this.processors;
    }
    
    public boolean shouldApplyWaterlogging() {
        return this.liquidSettings == LiquidSettings.APPLY_WATERLOGGING;
    }
    
    public StructureTemplate.Palette getRandomPalette(final List<StructureTemplate.Palette> palettes, final BlockPos pos) {
        final int size = palettes.size();
        if (size == 0) {
            throw new IllegalStateException("No palettes");
        }
        if (this.palette < 0) {
            return palettes.get(this.getRandom(pos).nextInt(size));
        }
        if (this.palette >= size) {
            throw new IllegalArgumentException("Palette index out of bounds. Got " + this.palette + " where there are only " + size + " palettes available.");
        }
        return palettes.get(this.palette);
    }
    
    public StructurePlaceSettings setFinalizeEntities(final boolean finalizeEntities) {
        this.finalizeEntities = finalizeEntities;
        return this;
    }
    
    public boolean shouldFinalizeEntities() {
        return this.finalizeEntities;
    }
}
