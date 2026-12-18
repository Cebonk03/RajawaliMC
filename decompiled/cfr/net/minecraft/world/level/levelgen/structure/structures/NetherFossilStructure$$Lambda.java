/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.structures;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.NetherFossilStructure;

final class NetherFossilStructure$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String xqXnWOOjKW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NetherFossilStructure$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new NetherFossilStructure((Structure.StructureSettings)object, (HeightProvider)object2);
    }
}

