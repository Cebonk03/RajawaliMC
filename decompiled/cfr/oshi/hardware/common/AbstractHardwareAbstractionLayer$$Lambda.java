/*
 * Decompiled with CFR 0.152.
 */
package oshi.hardware.common;

import java.util.function.Supplier;
import oshi.hardware.common.AbstractHardwareAbstractionLayer;

final class AbstractHardwareAbstractionLayer$$Lambda
implements Supplier {
    private final AbstractHardwareAbstractionLayer arg$1;
    private static transient /* synthetic */ String ThTnysvWSh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AbstractHardwareAbstractionLayer$$Lambda(AbstractHardwareAbstractionLayer abstractHardwareAbstractionLayer) {
        this.arg$1 = abstractHardwareAbstractionLayer;
    }

    public Object get() {
        return this.arg$1.createSensors();
    }
}

