/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.api;

import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;
import me.lucko.spark.paper.PaperSparkPlugin;
import me.lucko.spark.paper.api.Compatibility;
import me.lucko.spark.paper.api.PaperClassLookup;
import me.lucko.spark.paper.api.PaperScheduler;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;

public interface PaperSparkModule {
    public static PaperSparkModule create(Compatibility compatibility, Server server, Logger logger, PaperScheduler scheduler, PaperClassLookup classLookup) {
        return new PaperSparkPlugin(server, logger, scheduler, classLookup);
    }

    public void enable();

    public void disable();

    public void executeCommand(CommandSender var1, String[] var2);

    public List<String> tabComplete(CommandSender var1, String[] var2);

    public boolean hasPermission(CommandSender var1);

    public Collection<String> getPermissions();

    public void onServerTickStart();

    public void onServerTickEnd(double var1);
}

