/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure;

import com.mojang.datafixers.util.Function4;
import java.util.Map;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;

final class Structure$StructureSettings$$Lambda
implements Function4 {
    private static transient /* synthetic */ String TaFOUfmWeJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Structure$StructureSettings$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new Structure.StructureSettings((HolderSet)object, (Map)object2, (GenerationStep.Decoration)object3, (TerrainAdjustment)object4);
    }
}

