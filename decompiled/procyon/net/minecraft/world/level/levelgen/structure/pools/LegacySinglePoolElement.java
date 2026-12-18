// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import java.util.Optional;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.resources.Identifier;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;

public class LegacySinglePoolElement extends SinglePoolElement
{
    public static final MapCodec<LegacySinglePoolElement> CODEC;
    
    protected LegacySinglePoolElement(final Either<Identifier, StructureTemplate> template, final Holder<StructureProcessorList> processors, final StructureTemplatePool.Projection projection, final Optional<LiquidSettings> overrideLiquidSettings) {
        super(template, processors, projection, overrideLiquidSettings);
    }
    
    @Override
    protected StructurePlaceSettings getSettings(final Rotation rotation, final BoundingBox boundingBox, final LiquidSettings liquidSettings, final boolean offset) {
        final StructurePlaceSettings structurePlaceSettings = super.getSettings(rotation, boundingBox, liquidSettings, offset);
        structurePlaceSettings.popProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        structurePlaceSettings.addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        return structurePlaceSettings;
    }
    
    @Override
    public StructurePoolElementType<?> getType() {
        return StructurePoolElementType.LEGACY;
    }
    
    @Override
    public String toString() {
        return "LegacySingle[" + String.valueOf(super.template);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(SinglePoolElement.templateCodec(), SinglePoolElement.processorsCodec(), StructurePoolElement.projectionCodec(), SinglePoolElement.overrideLiquidSettingsCodec()).apply(instance, LegacySinglePoolElement::new));
    }
}
