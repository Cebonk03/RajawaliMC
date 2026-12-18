/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V1022;

final class V1022$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String rBvtQdHhuK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V1022$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V1022.lambda$registerTypes$2(this.arg$1);
    }
}

