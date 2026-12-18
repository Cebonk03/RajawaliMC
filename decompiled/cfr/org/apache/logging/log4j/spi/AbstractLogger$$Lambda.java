/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.spi;

import java.util.function.Supplier;
import org.apache.logging.log4j.internal.DefaultLogBuilder;

final class AbstractLogger$$Lambda
implements Supplier {
    private static transient /* synthetic */ String iQVJriyqsC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AbstractLogger$$Lambda() {
    }

    public Object get() {
        return new DefaultLogBuilder();
    }
}

