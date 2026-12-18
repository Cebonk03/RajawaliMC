/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.debug;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.util.debug.DebugStructureInfo;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

final class DebugStructureInfo$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String CaqugvxWde = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DebugStructureInfo$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new DebugStructureInfo((BoundingBox)object, (List)object2);
    }
}

