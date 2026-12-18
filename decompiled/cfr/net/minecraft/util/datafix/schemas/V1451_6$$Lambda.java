/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V1451_6;

final class V1451_6$$Lambda
implements Supplier {
    private final Map arg$1;
    private final Schema arg$2;
    private static transient /* synthetic */ String vZkggbdnfv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V1451_6$$Lambda(Map map, Schema schema) {
        this.arg$1 = map;
        this.arg$2 = schema;
    }

    public Object get() {
        return V1451_6.lambda$registerTypes$2(this.arg$1, this.arg$2);
    }
}

