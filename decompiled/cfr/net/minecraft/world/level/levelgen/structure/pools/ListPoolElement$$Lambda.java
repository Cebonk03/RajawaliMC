/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.pools;

import java.util.function.Consumer;
import net.minecraft.world.level.levelgen.structure.pools.ListPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

final class ListPoolElement$$Lambda
implements Consumer {
    private final StructureTemplatePool.Projection arg$1;
    private static transient /* synthetic */ String MNKQBlNxSF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ListPoolElement$$Lambda(StructureTemplatePool.Projection projection) {
        this.arg$1 = projection;
    }

    public void accept(Object object) {
        ListPoolElement.lambda$setProjectionOnEachElement$5(this.arg$1, (StructurePoolElement)object);
    }
}

