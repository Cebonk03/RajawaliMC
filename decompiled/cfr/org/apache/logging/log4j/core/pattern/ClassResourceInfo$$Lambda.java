/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.pattern;

import java.util.function.Consumer;
import org.apache.logging.log4j.core.pattern.ClassResourceInfo;

final class ClassResourceInfo$$Lambda
implements Consumer {
    private final String arg$1;
    private final String arg$2;
    private final String arg$3;
    private static transient /* synthetic */ String lTwqCXVFva = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClassResourceInfo$$Lambda(String string, String string2, String string3) {
        this.arg$1 = string;
        this.arg$2 = string2;
        this.arg$3 = string3;
    }

    public void accept(Object object) {
        ClassResourceInfo.lambda$new$1(this.arg$1, this.arg$2, this.arg$3, (StringBuilder)object);
    }
}

