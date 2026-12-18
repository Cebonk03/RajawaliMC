/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure;

import com.mojang.datafixers.DataFixer;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.levelgen.structure.LegacyStructureDataHandler;

final class LegacyStructureDataHandler$$Lambda
implements Supplier {
    private final Supplier arg$1;
    private final List arg$2;
    private final DataFixer arg$3;
    private static transient /* synthetic */ String APxYqiNEot = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LegacyStructureDataHandler$$Lambda(Supplier supplier, List list, DataFixer dataFixer) {
        this.arg$1 = supplier;
        this.arg$2 = list;
        this.arg$3 = dataFixer;
    }

    public Object get() {
        return LegacyStructureDataHandler.lambda$getLegacyTagFixer$11(this.arg$1, this.arg$2, this.arg$3);
    }
}

