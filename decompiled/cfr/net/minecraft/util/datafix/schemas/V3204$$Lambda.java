/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V3204;

final class V3204$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String igNqUrpCbG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V3204$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V3204.lambda$registerBlockEntities$0(this.arg$1);
    }
}

