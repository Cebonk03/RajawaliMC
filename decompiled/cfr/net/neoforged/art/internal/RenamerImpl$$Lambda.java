/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.art.internal;

import java.util.Comparator;
import net.neoforged.art.api.Transformer;
import net.neoforged.art.internal.RenamerImpl;

final class RenamerImpl$$Lambda
implements Comparator {
    private final RenamerImpl arg$1;
    private static transient /* synthetic */ String FfCmjHzbqB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RenamerImpl$$Lambda(RenamerImpl renamerImpl) {
        this.arg$1 = renamerImpl;
    }

    public int compare(Object object, Object object2) {
        return this.arg$1.compare((Transformer.Entry)object, (Transformer.Entry)object2);
    }
}

