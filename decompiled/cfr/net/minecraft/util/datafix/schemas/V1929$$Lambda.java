/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Function;
import net.minecraft.util.datafix.schemas.V1929;

final class V1929$$Lambda
implements Function {
    private final Schema arg$1;
    private static transient /* synthetic */ String ryqmgVGtfq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V1929$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object apply(Object object) {
        return V1929.lambda$registerEntities$1(this.arg$1, (String)object);
    }
}

