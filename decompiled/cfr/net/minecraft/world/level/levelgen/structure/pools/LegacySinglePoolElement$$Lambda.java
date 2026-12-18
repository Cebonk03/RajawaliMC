/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.pools.LegacySinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

final class LegacySinglePoolElement$$Lambda
implements Function4 {
    private static transient /* synthetic */ String LWObBuPBIm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LegacySinglePoolElement$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new LegacySinglePoolElement((Either)object, (Holder)object2, (StructureTemplatePool.Projection)object3, (Optional)object4);
    }
}

