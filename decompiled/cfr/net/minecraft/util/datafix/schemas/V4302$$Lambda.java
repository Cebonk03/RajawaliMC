/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V4302;

final class V4302$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String QukTTwqEZB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V4302$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V4302.lambda$registerBlockEntities$0(this.arg$1);
    }
}

