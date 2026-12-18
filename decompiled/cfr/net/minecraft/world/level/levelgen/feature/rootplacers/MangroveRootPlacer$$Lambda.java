/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacement;
import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

final class MangroveRootPlacer$$Lambda
implements Function4 {
    private static transient /* synthetic */ String CmVlbjrOkI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MangroveRootPlacer$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new MangroveRootPlacer((IntProvider)object, (BlockStateProvider)object2, (Optional)object3, (MangroveRootPlacement)object4);
    }
}

