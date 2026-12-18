/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;

final class ApplyBonusCount$$Lambda
implements Function3 {
    private static transient /* synthetic */ String VPsNCJlOSI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ApplyBonusCount$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ApplyBonusCount((List)object, (Holder)object2, (ApplyBonusCount.Formula)object3);
    }
}

