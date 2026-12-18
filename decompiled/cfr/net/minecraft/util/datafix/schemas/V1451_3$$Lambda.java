/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V1451_3;

final class V1451_3$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String axnlCKiUbj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V1451_3$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V1451_3.lambda$registerEntities$11(this.arg$1);
    }
}

