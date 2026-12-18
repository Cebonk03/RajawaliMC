// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper;

import org.bukkit.event.Listener;
import me.lucko.spark.paper.common.tick.TickReporter;
import me.lucko.spark.paper.common.tick.AbstractTickReporter;

public class PaperTickReporter extends AbstractTickReporter implements TickReporter, Listener
{
    private boolean open;
    
    public PaperTickReporter() {
        this.open = false;
    }
    
    @Override
    public void start() {
        this.open = true;
    }
    
    @Override
    public void close() {
        this.open = false;
    }
    
    public void onTick(final double duration) {
        if (this.open) {
            super.onTick(duration);
        }
    }
}
