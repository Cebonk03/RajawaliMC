/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.util;

import java.util.Collection;
import java.util.function.Predicate;
import org.apache.logging.log4j.util.ServiceLoaderUtil;

final class ServiceLoaderUtil$$Lambda
implements Predicate {
    private final Collection arg$1;
    private static transient /* synthetic */ String eLLJqmQzbS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServiceLoaderUtil$$Lambda(Collection collection) {
        this.arg$1 = collection;
    }

    public boolean test(Object object) {
        return ServiceLoaderUtil.lambda$safeStream$0(this.arg$1, object);
    }
}

