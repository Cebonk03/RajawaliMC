/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V3081;

final class V3081$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String yoFQDBgmVN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V3081$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V3081.lambda$registerEntities$0(this.arg$1);
    }
}

