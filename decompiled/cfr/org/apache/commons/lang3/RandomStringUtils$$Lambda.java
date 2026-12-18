/*
 * Decompiled with CFR 0.152.
 */
package org.apache.commons.lang3;

import java.util.function.Supplier;
import org.apache.commons.lang3.RandomUtils;

final class RandomStringUtils$$Lambda
implements Supplier {
    private static transient /* synthetic */ String yqLeuabCTy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RandomStringUtils$$Lambda() {
    }

    public Object get() {
        return RandomUtils.secureStrong();
    }
}

