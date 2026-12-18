// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.dimension;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.core.Holder;

record LevelStem(Holder<DimensionType> type, ChunkGenerator generator) {
    public static final Codec<LevelStem> CODEC;
    public static final ResourceKey<LevelStem> OVERWORLD;
    public static final ResourceKey<LevelStem> NETHER;
    public static final ResourceKey<LevelStem> END;
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(DimensionType.CODEC.fieldOf("type").forGetter(LevelStem::type), ChunkGenerator.CODEC.fieldOf("generator").forGetter(LevelStem::generator)).apply(instance, instance.stable(LevelStem::new)));
        OVERWORLD = ResourceKey.create((ResourceKey<? extends Registry<LevelStem>>)Registries.LEVEL_STEM, Identifier.withDefaultNamespace("overworld"));
        NETHER = ResourceKey.create((ResourceKey<? extends Registry<LevelStem>>)Registries.LEVEL_STEM, Identifier.withDefaultNamespace("the_nether"));
        END = ResourceKey.create((ResourceKey<? extends Registry<LevelStem>>)Registries.LEVEL_STEM, Identifier.withDefaultNamespace("the_end"));
    }
}
