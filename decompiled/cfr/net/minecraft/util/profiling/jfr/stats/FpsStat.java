/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.profiling.jfr.stats;

import jdk.jfr.consumer.RecordedEvent;

public record FpsStat(int fps) {
    private static transient /* synthetic */ String TXhJNomeol = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static FpsStat from(RecordedEvent event, String field) {
        return new FpsStat(event.getInt(field));
    }
}

