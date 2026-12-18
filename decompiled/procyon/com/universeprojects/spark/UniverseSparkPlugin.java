// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.spark;

import java.util.Set;
import me.lucko.spark.paper.api.PaperClassLookup;
import me.lucko.spark.paper.api.PaperScheduler;
import java.util.logging.Logger;
import org.bukkit.Server;
import me.lucko.spark.paper.common.sampler.ThreadDumper;
import me.lucko.spark.paper.PaperSparkPlugin;

public class UniverseSparkPlugin extends PaperSparkPlugin
{
    private final ThreadDumper threadDumper;
    
    public UniverseSparkPlugin(final Server server, final java.util.logging.Logger logger, final PaperScheduler scheduler, final PaperClassLookup classLookup) {
        super(server, logger, scheduler, classLookup);
        this.threadDumper = new ThreadDumper.Regex(Set.of("Server thread", "^universe-.*"));
    }
    
    @Override
    public ThreadDumper getDefaultThreadDumper() {
        return this.threadDumper;
    }
}
