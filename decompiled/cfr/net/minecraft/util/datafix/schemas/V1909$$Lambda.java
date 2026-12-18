/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V1909;

final class V1909$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String UAitcmRwGM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V1909$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V1909.lambda$registerBlockEntities$0(this.arg$1);
    }
}

