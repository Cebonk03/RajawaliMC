/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.io;

import com.google.common.graph.SuccessorsFunction;
import com.google.common.io.Files;
import java.io.File;

final class Files$$Lambda
implements SuccessorsFunction {
    private static transient /* synthetic */ String cQwjMZjNTH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Files$$Lambda() {
    }

    public Iterable successors(Object object) {
        return Files.lambda$static$0((File)object);
    }
}

