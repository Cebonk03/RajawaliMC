// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;

record MangroveRootPlacement(HolderSet<Block> canGrowThrough, HolderSet<Block> muddyRootsIn, BlockStateProvider muddyRootsProvider, int maxRootWidth, int maxRootLength, float randomSkewChance) {
    public static final Codec<MangroveRootPlacement> CODEC;
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("can_grow_through").forGetter(placement -> placement.canGrowThrough), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("muddy_roots_in").forGetter(placement -> placement.muddyRootsIn), BlockStateProvider.CODEC.fieldOf("muddy_roots_provider").forGetter(placement -> placement.muddyRootsProvider), Codec.intRange(1, 12).fieldOf("max_root_width").forGetter(placement -> placement.maxRootWidth), Codec.intRange(1, 64).fieldOf("max_root_length").forGetter(placement -> placement.maxRootLength), Codec.floatRange(0.0f, 1.0f).fieldOf("random_skew_chance").forGetter(placement -> placement.randomSkewChance)).apply(instance, MangroveRootPlacement::new));
    }
}
