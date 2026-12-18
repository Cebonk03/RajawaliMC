/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V4059;

final class V4059$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String bseyBmKFnY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V4059$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V4059.lambda$components$1(this.arg$1);
    }
}

