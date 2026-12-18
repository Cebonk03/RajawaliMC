/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Consumer;
import net.minecraft.core.Direction;

final class MultifaceGrowthConfiguration$$Lambda
implements Consumer {
    private final ObjectArrayList arg$1;
    private static transient /* synthetic */ String PzQPfDtbNm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MultifaceGrowthConfiguration$$Lambda(ObjectArrayList objectArrayList) {
        this.arg$1 = objectArrayList;
    }

    public void accept(Object object) {
        boolean bl = this.arg$1.add((Direction)object);
    }
}

