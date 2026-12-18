/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.debug;

import java.util.function.BiFunction;
import net.minecraft.util.debug.DebugStructureInfo;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

final class DebugStructureInfo$Piece$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String kgVxITpHym = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DebugStructureInfo$Piece$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new DebugStructureInfo.Piece((BoundingBox)object, (Boolean)object2);
    }
}

