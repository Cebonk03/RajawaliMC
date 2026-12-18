/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.BiFunction;
import net.minecraft.util.datafix.schemas.V4656;

final class DataFixers$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String mtADATyZzg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DataFixers$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new V4656((Integer)object, (Schema)object2);
    }
}

