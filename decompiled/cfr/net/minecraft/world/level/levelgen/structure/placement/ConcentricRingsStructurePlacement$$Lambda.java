/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.datafixers.util.Function9;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

final class ConcentricRingsStructurePlacement$$Lambda
implements Function9 {
    private static transient /* synthetic */ String EpwlRdmbeU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConcentricRingsStructurePlacement$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8, Object object9) {
        return new ConcentricRingsStructurePlacement((Vec3i)object, (StructurePlacement.FrequencyReductionMethod)object2, ((Float)object3).floatValue(), (Integer)object4, (Optional)object5, (Integer)object6, (Integer)object7, (Integer)object8, (HolderSet)object9);
    }
}

