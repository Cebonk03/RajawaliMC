/*
 * Decompiled with CFR 0.152.
 */
package oshi.driver.linux.proc;

import java.util.function.Predicate;
import oshi.driver.linux.proc.CpuInfo;

final class CpuInfo$$Lambda
implements Predicate {
    private static transient /* synthetic */ String ByDymjifaW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CpuInfo$$Lambda() {
    }

    public boolean test(Object object) {
        return CpuInfo.lambda$queryFeatureFlags$0((String)object);
    }
}

