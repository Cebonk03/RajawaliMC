/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.V703;

final class V703$$Lambda
implements Supplier {
    private final Schema arg$1;
    private static transient /* synthetic */ String ccUXCFpapY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V703$$Lambda(Schema schema) {
        this.arg$1 = schema;
    }

    public Object get() {
        return V703.lambda$registerEntities$4(this.arg$1);
    }
}

