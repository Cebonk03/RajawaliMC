/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Function;
import net.minecraft.util.datafix.schemas.V4300;

final class V4300$$Lambda
implements Function {
    private final Schema arg$1;
    private static transient /* synthetic */ String PsNzUvESDi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V4300$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object apply(Object object) {
        return V4300.lambda$registerEntities$3(this.arg$1, (String)object);
    }
}

