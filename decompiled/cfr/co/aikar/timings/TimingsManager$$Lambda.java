/*
 * Decompiled with CFR 0.152.
 */
package co.aikar.timings;

import co.aikar.timings.TimingHandler;
import co.aikar.timings.TimingIdentifier;
import java.util.function.Function;

final class TimingsManager$$Lambda
implements Function {
    private static transient /* synthetic */ String GXygqgpkIE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TimingsManager$$Lambda() {
    }

    public Object apply(Object object) {
        return new TimingHandler((TimingIdentifier)object);
    }
}

