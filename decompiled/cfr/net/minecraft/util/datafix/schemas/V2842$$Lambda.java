/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V2842;

final class V2842$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String IGXihaIHUF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V2842$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V2842.lambda$registerTypes$0(this.arg$1);
    }
}

