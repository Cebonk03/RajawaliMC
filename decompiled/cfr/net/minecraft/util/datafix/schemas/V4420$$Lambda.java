/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Function;
import net.minecraft.util.datafix.schemas.V4420;

final class V4420$$Lambda
implements Function {
    private final Schema arg$1;
    private static transient /* synthetic */ String tUZsgjbwkk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V4420$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object apply(Object object) {
        return V4420.lambda$registerEntities$0(this.arg$1, (String)object);
    }
}

