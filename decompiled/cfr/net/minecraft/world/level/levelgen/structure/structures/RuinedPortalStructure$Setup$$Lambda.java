/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.datafixers.util.Function8;
import net.minecraft.world.level.levelgen.structure.structures.RuinedPortalPiece;
import net.minecraft.world.level.levelgen.structure.structures.RuinedPortalStructure;

final class RuinedPortalStructure$Setup$$Lambda
implements Function8 {
    private static transient /* synthetic */ String eEmKOefvRm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RuinedPortalStructure$Setup$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6, Object object7, Object object8) {
        return new RuinedPortalStructure.Setup((RuinedPortalPiece.VerticalPlacement)object, ((Float)object2).floatValue(), ((Float)object3).floatValue(), (Boolean)object4, (Boolean)object5, (Boolean)object6, (Boolean)object7, ((Float)object8).floatValue());
    }
}

