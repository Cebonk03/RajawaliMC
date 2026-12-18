// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.annotations.VisibleForTesting;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import java.util.stream.Stream;
import java.util.Objects;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import java.util.Iterator;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import java.util.List;
import com.mojang.serialization.MapCodec;

public class ListPoolElement extends StructurePoolElement
{
    public static final MapCodec<ListPoolElement> CODEC;
    private final List<StructurePoolElement> elements;
    
    public ListPoolElement(final List<StructurePoolElement> elements, final StructureTemplatePool.Projection projection) {
        super(projection);
        if (elements.isEmpty()) {
            throw new IllegalArgumentException("Elements are empty");
        }
        this.elements = elements;
        this.setProjectionOnEachElement(projection);
    }
    
    @Override
    public Vec3i getSize(final StructureTemplateManager structureTemplateManager, final Rotation rotation) {
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        for (final StructurePoolElement structurePoolElement : this.elements) {
            final Vec3i size = structurePoolElement.getSize(structureTemplateManager, rotation);
            i = Math.max(i, size.getX());
            i2 = Math.max(i2, size.getY());
            i3 = Math.max(i3, size.getZ());
        }
        return new Vec3i(i, i2, i3);
    }
    
    @Override
    public List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(final StructureTemplateManager structureTemplateManager, final BlockPos pos, final Rotation rotation, final RandomSource random) {
        return this.elements.get(0).getShuffledJigsawBlocks(structureTemplateManager, pos, rotation, random);
    }
    
    @Override
    public BoundingBox getBoundingBox(final StructureTemplateManager structureTemplateManager, final BlockPos pos, final Rotation rotation) {
        final Stream<Object> map;
        final Stream<BoundingBox> stream = (Stream<BoundingBox>)(map = this.elements.stream().filter(structurePoolElement -> structurePoolElement != EmptyPoolElement.INSTANCE).map(structurePoolElement -> structurePoolElement.getBoundingBox(structureTemplateManager, pos, rotation)));
        Objects.requireNonNull(map);
        return BoundingBox.encapsulatingBoxes((Iterable<BoundingBox>)map::iterator).orElseThrow(() -> new IllegalStateException("Unable to calculate boundingbox for ListPoolElement"));
    }
    
    @Override
    public boolean place(final StructureTemplateManager structureTemplateManager, final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final BlockPos offset, final BlockPos pos, final Rotation rotation, final BoundingBox box, final RandomSource random, final LiquidSettings liquidSettings, final boolean keepJigsaws) {
        for (final StructurePoolElement structurePoolElement : this.elements) {
            if (!structurePoolElement.place(structureTemplateManager, level, structureManager, generator, offset, pos, rotation, box, random, liquidSettings, keepJigsaws)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public StructurePoolElementType<?> getType() {
        return StructurePoolElementType.LIST;
    }
    
    @Override
    public StructurePoolElement setProjection(final StructureTemplatePool.Projection projection) {
        super.setProjection(projection);
        this.setProjectionOnEachElement(projection);
        return this;
    }
    
    @Override
    public String toString() {
        return "List[" + (String)this.elements.stream().map((Function<? super Object, ?>)Object::toString).collect((Collector<? super Object, ?, String>)Collectors.joining(", "));
    }
    
    private void setProjectionOnEachElement(final StructureTemplatePool.Projection projection) {
        this.elements.forEach(structurePoolElement -> structurePoolElement.setProjection(projection));
    }
    
    @VisibleForTesting
    public List<StructurePoolElement> getElements() {
        return this.elements;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(StructurePoolElement.CODEC.listOf().fieldOf("elements").forGetter(listPoolElement -> listPoolElement.elements), StructurePoolElement.projectionCodec()).apply(instance, ListPoolElement::new));
    }
}
