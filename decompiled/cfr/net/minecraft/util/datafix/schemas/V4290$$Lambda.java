/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V4290;

final class V4290$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String daqNEAatdP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V4290$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V4290.lambda$registerTypes$0(this.arg$1);
    }
}

