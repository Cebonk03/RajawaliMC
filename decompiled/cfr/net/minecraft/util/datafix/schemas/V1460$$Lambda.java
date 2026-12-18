/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V1460;

final class V1460$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String lIveWTwpnF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V1460$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V1460.lambda$registerTypes$61(this.arg$1);
    }
}

