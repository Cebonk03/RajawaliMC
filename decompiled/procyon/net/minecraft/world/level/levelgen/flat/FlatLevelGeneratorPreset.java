// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.flat;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;

record FlatLevelGeneratorPreset(Holder<Item> displayItem, FlatLevelGeneratorSettings settings) {
    public static final Codec<FlatLevelGeneratorPreset> DIRECT_CODEC;
    public static final Codec<Holder<FlatLevelGeneratorPreset>> CODEC;
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(Item.CODEC.fieldOf("display").forGetter(preset -> preset.displayItem), FlatLevelGeneratorSettings.CODEC.fieldOf("settings").forGetter(preset -> preset.settings)).apply(instance, FlatLevelGeneratorPreset::new));
        CODEC = RegistryFileCodec.create(Registries.FLAT_LEVEL_GENERATOR_PRESET, FlatLevelGeneratorPreset.DIRECT_CODEC);
    }
}
