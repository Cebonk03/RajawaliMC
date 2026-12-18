/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix;

final class StructuresBecomeConfiguredFix$Conversion$$Lambda
implements Consumer {
    private final ImmutableMap.Builder arg$1;
    private final Map.Entry arg$2;
    private static transient /* synthetic */ String YNQhBcQcMQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StructuresBecomeConfiguredFix$Conversion$$Lambda(ImmutableMap.Builder builder, Map.Entry entry) {
        this.arg$1 = builder;
        this.arg$2 = entry;
    }

    public void accept(Object object) {
        StructuresBecomeConfiguredFix.Conversion.lambda$unpack$0(this.arg$1, this.arg$2, (String)object);
    }
}

