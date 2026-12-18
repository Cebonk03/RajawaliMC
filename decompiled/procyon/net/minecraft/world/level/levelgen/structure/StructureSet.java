// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import java.util.List;

record StructureSet(List<StructureSelectionEntry> structures, StructurePlacement placement) {
    public static final Codec<StructureSet> DIRECT_CODEC;
    public static final Codec<Holder<StructureSet>> CODEC;
    
    public StructureSet(final Holder<Structure> structure, final StructurePlacement placement) {
        this(List.of(new StructureSelectionEntry(structure, 1)), placement);
    }
    
    public static StructureSelectionEntry entry(final Holder<Structure> structure, final int weight) {
        return new StructureSelectionEntry(structure, weight);
    }
    
    public static StructureSelectionEntry entry(final Holder<Structure> structure) {
        return new StructureSelectionEntry(structure, 1);
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(StructureSelectionEntry.CODEC.listOf().fieldOf("structures").forGetter(StructureSet::structures), StructurePlacement.CODEC.fieldOf("placement").forGetter(StructureSet::placement)).apply(instance, StructureSet::new));
        CODEC = RegistryFileCodec.create(Registries.STRUCTURE_SET, StructureSet.DIRECT_CODEC);
    }
    
    record StructureSelectionEntry(Holder<Structure> structure, int weight) {
        public static final Codec<StructureSelectionEntry> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Structure.CODEC.fieldOf("structure").forGetter(StructureSelectionEntry::structure), ExtraCodecs.POSITIVE_INT.fieldOf("weight").forGetter(StructureSelectionEntry::weight)).apply(instance, StructureSelectionEntry::new));
        }
    }
}
