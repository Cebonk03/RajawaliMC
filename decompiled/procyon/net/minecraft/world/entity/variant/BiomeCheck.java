// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.variant;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.HolderSet;

record BiomeCheck(HolderSet<Biome> requiredBiomes) implements SpawnCondition {
    public static final MapCodec<BiomeCheck> MAP_CODEC;
    
    @Override
    public boolean test(final SpawnContext context) {
        return this.requiredBiomes.contains(context.biome());
    }
    
    @Override
    public MapCodec<BiomeCheck> codec() {
        return BiomeCheck.MAP_CODEC;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BIOME).fieldOf("biomes").forGetter(BiomeCheck::requiredBiomes)).apply(instance, BiomeCheck::new));
    }
}
