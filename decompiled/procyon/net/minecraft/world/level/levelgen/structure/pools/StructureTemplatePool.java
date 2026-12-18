// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools;

import net.minecraft.world.level.levelgen.structure.templatesystem.GravityProcessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.StringRepresentable;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import java.util.function.Supplier;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import com.google.common.collect.Lists;
import java.util.function.Function;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import org.apache.commons.lang3.mutable.MutableObject;

public class StructureTemplatePool
{
    private static final int SIZE_UNSET = Integer.MIN_VALUE;
    private static final MutableObject<Codec<Holder<StructureTemplatePool>>> CODEC_REFERENCE;
    public static final Codec<StructureTemplatePool> DIRECT_CODEC;
    public static final Codec<Holder<StructureTemplatePool>> CODEC;
    private final List<Pair<StructurePoolElement, Integer>> rawTemplates;
    private final ObjectArrayList<StructurePoolElement> templates;
    private final Holder<StructureTemplatePool> fallback;
    private int maxSize;
    
    public StructureTemplatePool(final Holder<StructureTemplatePool> fallback, final List<Pair<StructurePoolElement, Integer>> rawTemplates) {
        this.maxSize = Integer.MIN_VALUE;
        this.rawTemplates = rawTemplates;
        this.templates = new ObjectArrayList<StructurePoolElement>();
        for (final Pair<StructurePoolElement, Integer> pair : rawTemplates) {
            final StructurePoolElement structurePoolElement = pair.getFirst();
            for (int i = 0; i < pair.getSecond(); ++i) {
                this.templates.add(structurePoolElement);
            }
        }
        this.fallback = fallback;
    }
    
    public StructureTemplatePool(final Holder<StructureTemplatePool> fallback, final List<Pair<Function<Projection, ? extends StructurePoolElement>, Integer>> rawTemplateFactories, final Projection projection) {
        this.maxSize = Integer.MIN_VALUE;
        this.rawTemplates = (List<Pair<StructurePoolElement, Integer>>)Lists.newArrayList();
        this.templates = new ObjectArrayList<StructurePoolElement>();
        for (final Pair<Function<Projection, ? extends StructurePoolElement>, Integer> pair : rawTemplateFactories) {
            final StructurePoolElement structurePoolElement = pair.getFirst().apply(projection);
            this.rawTemplates.add(Pair.of(structurePoolElement, pair.getSecond()));
            for (int i = 0; i < pair.getSecond(); ++i) {
                this.templates.add(structurePoolElement);
            }
        }
        this.fallback = fallback;
    }
    
    public int getMaxSize(final StructureTemplateManager structureTemplateManager) {
        if (this.maxSize == Integer.MIN_VALUE) {
            this.maxSize = this.templates.stream().filter(template -> template != EmptyPoolElement.INSTANCE).mapToInt(template -> template.getBoundingBox(structureTemplateManager, BlockPos.ZERO, Rotation.NONE).getYSpan()).max().orElse(0);
        }
        return this.maxSize;
    }
    
    @VisibleForTesting
    public List<Pair<StructurePoolElement, Integer>> getTemplates() {
        return this.rawTemplates;
    }
    
    public Holder<StructureTemplatePool> getFallback() {
        return this.fallback;
    }
    
    public StructurePoolElement getRandomTemplate(final RandomSource random) {
        return this.templates.isEmpty() ? EmptyPoolElement.INSTANCE : this.templates.get(random.nextInt(this.templates.size()));
    }
    
    public List<StructurePoolElement> getShuffledTemplates(final RandomSource random) {
        return Util.shuffledCopy(this.templates, random);
    }
    
    public int size() {
        return this.templates.size();
    }
    
    static {
        CODEC_REFERENCE = new MutableObject<Codec<Holder<StructureTemplatePool>>>();
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.lazyInitialized(StructureTemplatePool.CODEC_REFERENCE).fieldOf("fallback").forGetter(StructureTemplatePool::getFallback), Codec.mapPair(StructurePoolElement.CODEC.fieldOf("element"), Codec.intRange(1, 150).fieldOf("weight")).codec().listOf().fieldOf("elements").forGetter(structureTemplatePool -> structureTemplatePool.rawTemplates)).apply(instance, StructureTemplatePool::new));
        final RegistryFileCodec<StructureTemplatePool> create = RegistryFileCodec.create(Registries.TEMPLATE_POOL, StructureTemplatePool.DIRECT_CODEC);
        final MutableObject<Codec<Holder<StructureTemplatePool>>> codec_REFERENCE = StructureTemplatePool.CODEC_REFERENCE;
        Objects.requireNonNull(codec_REFERENCE);
        CODEC = Util.make(create, codec_REFERENCE::setValue);
    }
    
    public enum Projection implements StringRepresentable
    {
        TERRAIN_MATCHING("terrain_matching", (ImmutableList<StructureProcessor>)ImmutableList.of(new GravityProcessor(Heightmap.Types.WORLD_SURFACE_WG, -1))), 
        RIGID("rigid", ImmutableList.of());
        
        public static final EnumCodec<Projection> CODEC;
        private final String name;
        private final ImmutableList<StructureProcessor> processors;
        
        private Projection(final String name, final ImmutableList<StructureProcessor> processors) {
            this.name = name;
            this.processors = processors;
        }
        
        public String getName() {
            return this.name;
        }
        
        public static Projection byName(final String name) {
            return Projection.CODEC.byName(name);
        }
        
        public ImmutableList<StructureProcessor> getProcessors() {
            return this.processors;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Projection::values);
        }
    }
}
