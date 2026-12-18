/*
 * Decompiled with CFR 0.152.
 */
package oshi.hardware;

import java.util.function.Supplier;
import oshi.hardware.CentralProcessor;

final class CentralProcessor$ProcessorIdentifier$$Lambda
implements Supplier {
    private final CentralProcessor.ProcessorIdentifier arg$1;
    private static transient /* synthetic */ String YqQlHCdmSP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CentralProcessor$ProcessorIdentifier$$Lambda(CentralProcessor.ProcessorIdentifier processorIdentifier) {
        this.arg$1 = processorIdentifier;
    }

    public Object get() {
        return this.arg$1.queryMicroarchitecture();
    }
}

