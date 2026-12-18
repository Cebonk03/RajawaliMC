// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.utils;

import java.util.logging.Level;
import java.util.logging.LogManager;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.plugin.PluginDescriptionFile;
import org.jspecify.annotations.NullMarked;
import java.util.logging.Logger;

@NullMarked
public class PaperPluginLogger extends Logger
{
    @Deprecated(forRemoval = true)
    public static Logger getLogger(final PluginDescriptionFile description) {
        return getLogger((PluginMeta)description);
    }
    
    public static Logger getLogger(final PluginMeta meta) {
        Logger logger = new PaperPluginLogger(meta);
        if (!LogManager.getLogManager().addLogger(logger)) {
            logger = LogManager.getLogManager().getLogger((meta.getLoggerPrefix() != null) ? meta.getLoggerPrefix() : meta.getName());
        }
        return logger;
    }
    
    private PaperPluginLogger(final PluginMeta meta) {
        super((meta.getLoggerPrefix() != null) ? meta.getLoggerPrefix() : meta.getName(), null);
    }
    
    @Override
    public void setParent(final Logger parent) {
        if (this.getParent() != null) {
            this.warning("Ignoring attempt to change parent of plugin logger");
        }
        else {
            this.log(Level.FINE, "Setting plugin logger parent to {0}", parent);
            super.setParent(parent);
        }
    }
}
