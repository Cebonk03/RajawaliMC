/*
 * Decompiled with CFR 0.152.
 */
package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.function.BiConsumer;

final class IntArrayList$$Lambda
implements BiConsumer {
    private static transient /* synthetic */ String kUWsUqHCAb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IntArrayList$$Lambda() {
    }

    public void accept(Object object, Object object2) {
        boolean bl = ((IntList)((IntArrayList)object)).addAll((IntArrayList)object2);
    }
}

