/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.spark;

import java.util.Set;
import java.util.logging.Logger;
import me.lucko.spark.paper.PaperSparkPlugin;
import me.lucko.spark.paper.api.PaperClassLookup;
import me.lucko.spark.paper.api.PaperScheduler;
import me.lucko.spark.paper.common.sampler.ThreadDumper;
import org.bukkit.Server;

public class UniverseSparkPlugin
extends PaperSparkPlugin {
    private final ThreadDumper threadDumper = new ThreadDumper.Regex(Set.of("Server thread", "^universe-.*"));
    private static transient /* synthetic */ String AocOxcHRQd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public UniverseSparkPlugin(Server server, Logger logger, PaperScheduler scheduler, PaperClassLookup classLookup) {
        super(server, logger, scheduler, classLookup);
    }

    @Override
    public ThreadDumper getDefaultThreadDumper() {
        return this.threadDumper;
    }
}

