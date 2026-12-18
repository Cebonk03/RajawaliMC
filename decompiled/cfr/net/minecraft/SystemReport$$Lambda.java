/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft;

import java.util.function.BiConsumer;
import net.minecraft.SystemReport;

final class SystemReport$$Lambda
implements BiConsumer {
    private final StringBuilder arg$1;
    private static transient /* synthetic */ String NpwZBLaSbZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SystemReport$$Lambda(StringBuilder stringBuilder) {
        this.arg$1 = stringBuilder;
    }

    public void accept(Object object, Object object2) {
        SystemReport.lambda$appendToCrashReportString$25(this.arg$1, (String)object, (String)object2);
    }
}

