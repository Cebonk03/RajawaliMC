/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.util;

import org.apache.logging.log4j.core.util.BasicAuthorizationProvider;
import org.apache.logging.log4j.util.PropertiesUtil;
import org.apache.logging.log4j.util.Supplier;

final class BasicAuthorizationProvider$$Lambda
implements Supplier {
    private final PropertiesUtil arg$1;
    private static transient /* synthetic */ String TuIMfQXwwr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BasicAuthorizationProvider$$Lambda(PropertiesUtil propertiesUtil) {
        this.arg$1 = propertiesUtil;
    }

    @Override
    public Object get() {
        return BasicAuthorizationProvider.lambda$new$2(this.arg$1);
    }
}

