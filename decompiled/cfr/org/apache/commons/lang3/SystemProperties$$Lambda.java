/*
 * Decompiled with CFR 0.152.
 */
package org.apache.commons.lang3;

import java.util.function.Supplier;
import org.apache.commons.lang3.SystemProperties;

final class SystemProperties$$Lambda
implements Supplier {
    private final String arg$1;
    private static transient /* synthetic */ String ZATEubmSYr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SystemProperties$$Lambda(String string) {
        this.arg$1 = string;
    }

    public Object get() {
        return SystemProperties.lambda$getProperty$0(this.arg$1);
    }
}

