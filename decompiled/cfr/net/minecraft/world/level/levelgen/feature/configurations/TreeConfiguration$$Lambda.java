/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function10;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.FeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;

final class TreeConfiguration$$Lambda
implements Function10 {
    private static transient /* synthetic */ String uNidSfAJqJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TreeConfiguration$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9, Object object10) {
        return new TreeConfiguration((BlockStateProvider)object, (TrunkPlacer)object2, (BlockStateProvider)object3, (FoliagePlacer)object4, (Optional)object5, (BlockStateProvider)object6, (FeatureSize)object7, (List)object8, (Boolean)object9, (Boolean)object10);
    }
}

