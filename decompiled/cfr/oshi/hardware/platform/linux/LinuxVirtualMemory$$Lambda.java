/*
 * Decompiled with CFR 0.152.
 */
package oshi.hardware.platform.linux;

import java.util.function.Supplier;
import oshi.hardware.platform.linux.LinuxVirtualMemory;

final class LinuxVirtualMemory$$Lambda
implements Supplier {
    private static transient /* synthetic */ String iDNDyIQEyL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LinuxVirtualMemory$$Lambda() {
    }

    public Object get() {
        return LinuxVirtualMemory.queryVmStat();
    }
}

