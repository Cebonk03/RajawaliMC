/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function10;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

final class VegetationPatchConfiguration$$Lambda
implements Function10 {
    private static transient /* synthetic */ String tkoepEbfSw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private VegetationPatchConfiguration$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10) {
        return new VegetationPatchConfiguration((TagKey)object, (BlockStateProvider)object2, (Holder)object3, (CaveSurface)object4, (IntProvider)object5, ((Float)object6).floatValue(), (Integer)object7, ((Float)object8).floatValue(), (IntProvider)object9, ((Float)object10).floatValue());
    }
}

