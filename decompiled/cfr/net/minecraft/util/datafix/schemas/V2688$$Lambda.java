/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Function;
import net.minecraft.util.datafix.schemas.V2688;

final class V2688$$Lambda
implements Function {
    private final Schema arg$1;
    private static transient /* synthetic */ String TYmHLGQUcL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V2688$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object apply(Object object) {
        return V2688.lambda$registerEntities$0(this.arg$1, (String)object);
    }
}

