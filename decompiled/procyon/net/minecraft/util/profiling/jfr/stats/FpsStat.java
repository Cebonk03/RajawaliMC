// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.stats;

import jdk.jfr.consumer.RecordedEvent;

record FpsStat(int fps) {
    public static FpsStat from(final RecordedEvent event, final String field) {
        return new FpsStat(event.getInt(field));
    }
}
