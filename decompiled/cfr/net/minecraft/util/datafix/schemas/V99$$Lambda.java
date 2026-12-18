/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V99;

final class V99$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String AGqEpWUych = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V99$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V99.lambda$registerTypes$47(this.arg$1);
    }
}

