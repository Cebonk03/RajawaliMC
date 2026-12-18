// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.api;

import java.util.Collection;
import java.util.List;
import org.bukkit.command.CommandSender;
import me.lucko.spark.paper.PaperSparkPlugin;
import java.util.logging.Logger;
import org.bukkit.Server;

public interface PaperSparkModule
{
    default PaperSparkModule create(final Compatibility compatibility, final Server server, final Logger logger, final PaperScheduler scheduler, final PaperClassLookup classLookup) {
        return new PaperSparkPlugin(server, logger, scheduler, classLookup);
    }
    
    void enable();
    
    void disable();
    
    void executeCommand(final CommandSender p0, final String[] p1);
    
    List<String> tabComplete(final CommandSender p0, final String[] p1);
    
    boolean hasPermission(final CommandSender p0);
    
    Collection<String> getPermissions();
    
    void onServerTickStart();
    
    void onServerTickEnd(final double p0);
}
