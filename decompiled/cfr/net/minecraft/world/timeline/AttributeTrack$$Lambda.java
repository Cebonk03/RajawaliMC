/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.timeline;

import java.util.function.Function;
import net.minecraft.util.KeyframeTrack;
import net.minecraft.world.timeline.AttributeTrack;

final class AttributeTrack$$Lambda
implements Function {
    private final AttributeTrack arg$1;
    private static transient /* synthetic */ String tkyvsMFsIE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AttributeTrack$$Lambda(AttributeTrack attributeTrack) {
        this.arg$1 = attributeTrack;
    }

    public Object apply(Object object) {
        return AttributeTrack.lambda$validatePeriod$2(this.arg$1, (KeyframeTrack)object);
    }
}

