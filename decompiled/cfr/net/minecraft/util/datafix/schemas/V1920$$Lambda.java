/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V1920;

final class V1920$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String HODZCxjddz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V1920$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V1920.lambda$registerInventory$0(this.arg$1);
    }
}

