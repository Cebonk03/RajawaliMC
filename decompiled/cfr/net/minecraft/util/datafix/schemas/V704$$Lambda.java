/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V704;

final class V704$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String gkzfqQjowp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V704$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V704.lambda$registerTypes$4(this.arg$1);
    }
}

