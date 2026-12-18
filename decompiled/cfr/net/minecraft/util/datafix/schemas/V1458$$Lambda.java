/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V1458;

final class V1458$$Lambda
implements Supplier {
    private final Schema arg$1;
    private final Map arg$2;
    private static transient /* synthetic */ String bZmBwDNvnU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V1458$$Lambda(Schema schema, Map map) {
        this.arg$1 = schema;
        this.arg$2 = map;
    }

    public Object get() {
        return V1458.lambda$registerTypes$0(this.arg$1, this.arg$2);
    }
}

