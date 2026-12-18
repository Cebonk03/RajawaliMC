/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V3818_5;

final class V3818_5$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String lGNBQorWwy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V3818_5$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V3818_5.lambda$registerTypes$0(this.arg$1);
    }
}

