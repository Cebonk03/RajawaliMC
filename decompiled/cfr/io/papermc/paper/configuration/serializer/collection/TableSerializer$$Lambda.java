/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.serializer.collection;

import com.google.common.collect.Table;
import io.papermc.paper.configuration.serializer.collection.TableSerializer;
import java.util.function.BiConsumer;

final class TableSerializer$$Lambda
implements BiConsumer {
    private final Table arg$1;
    private final Object arg$2;
    private static transient /* synthetic */ String DKsrQzZPHW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TableSerializer$$Lambda(Table table, Object object) {
        this.arg$1 = table;
        this.arg$2 = object;
    }

    public void accept(Object object, Object object2) {
        TableSerializer.lambda$deserialize0$0(this.arg$1, this.arg$2, object, object2);
    }
}

