/*
 * Decompiled with CFR 0.152.
 */
package oshi.hardware.platform.linux;

import java.util.Map;
import java.util.function.Function;
import oshi.hardware.platform.linux.LinuxCentralProcessor;

final class LinuxCentralProcessor$$Lambda
implements Function {
    private final Map arg$1;
    private static transient /* synthetic */ String RAgoCzKTyj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LinuxCentralProcessor$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public Object apply(Object object) {
        return LinuxCentralProcessor.lambda$initProcessorCounts$0(this.arg$1, (Map.Entry)object);
    }
}

