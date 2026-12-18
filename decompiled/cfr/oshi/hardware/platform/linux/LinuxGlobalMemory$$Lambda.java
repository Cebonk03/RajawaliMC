/*
 * Decompiled with CFR 0.152.
 */
package oshi.hardware.platform.linux;

import java.util.function.Supplier;
import oshi.hardware.platform.linux.LinuxGlobalMemory;

final class LinuxGlobalMemory$$Lambda
implements Supplier {
    private final LinuxGlobalMemory arg$1;
    private static transient /* synthetic */ String TsCGhesPwP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LinuxGlobalMemory$$Lambda(LinuxGlobalMemory linuxGlobalMemory) {
        this.arg$1 = linuxGlobalMemory;
    }

    public Object get() {
        return this.arg$1.createVirtualMemory();
    }
}

