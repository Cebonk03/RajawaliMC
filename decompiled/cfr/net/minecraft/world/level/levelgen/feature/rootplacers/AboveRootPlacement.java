/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record AboveRootPlacement(BlockStateProvider aboveRootProvider, float aboveRootPlacementChance) {
    public static final Codec<AboveRootPlacement> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)BlockStateProvider.CODEC.fieldOf("above_root_provider")).forGetter(placement -> placement.aboveRootProvider), ((MapCodec)Codec.floatRange(0.0f, 1.0f).fieldOf("above_root_placement_chance")).forGetter(placement -> Float.valueOf(placement.aboveRootPlacementChance))).apply((Applicative<AboveRootPlacement, ?>)instance, AboveRootPlacement::new));
    private static transient /* synthetic */ String tfIjlgtesp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
}

