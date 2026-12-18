// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper;

import org.bukkit.event.Listener;
import me.lucko.spark.paper.common.tick.TickHook;
import me.lucko.spark.paper.common.tick.AbstractTickHook;

public class PaperTickHook extends AbstractTickHook implements TickHook, Listener
{
    private boolean open;
    
    public PaperTickHook() {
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
    
    public void onTick() {
        if (this.open) {
            super.onTick();
        }
    }
}
