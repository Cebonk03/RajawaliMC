/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V3938;

final class V3938$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String hxvHQGTKDs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V3938$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V3938.lambda$registerEntities$1(this.arg$1);
    }
}

