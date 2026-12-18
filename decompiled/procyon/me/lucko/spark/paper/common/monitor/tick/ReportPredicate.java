// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor.tick;

import net.kyori.adventure.text.Component;

public interface ReportPredicate
{
    boolean shouldReport(final double p0, final double p1, final double p2);
    
    Component monitoringStartMessage();
}
