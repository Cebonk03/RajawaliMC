/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization.codecs;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;

final class RecordCodecBuilder$Instance$$Lambda
implements Function {
    private final RecordCodecBuilder.Instance arg$1;
    private final RecordCodecBuilder arg$2;
    private final RecordCodecBuilder arg$3;
    private final RecordCodecBuilder arg$4;
    private final RecordCodecBuilder arg$5;
    private final RecordCodecBuilder arg$6;
    private static transient /* synthetic */ String GASDaogcdE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecordCodecBuilder$Instance$$Lambda(RecordCodecBuilder.Instance instance, RecordCodecBuilder recordCodecBuilder, RecordCodecBuilder recordCodecBuilder2, RecordCodecBuilder recordCodecBuilder3, RecordCodecBuilder recordCodecBuilder4, RecordCodecBuilder recordCodecBuilder5) {
        this.arg$1 = instance;
        this.arg$2 = recordCodecBuilder;
        this.arg$3 = recordCodecBuilder2;
        this.arg$4 = recordCodecBuilder3;
        this.arg$5 = recordCodecBuilder4;
        this.arg$6 = recordCodecBuilder5;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$ap4$8(this.arg$2, this.arg$3, this.arg$4, this.arg$5, this.arg$6, object);
    }
}

