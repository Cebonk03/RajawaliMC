// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.strategy;

import java.util.List;

public class PluginGraphCycleException extends RuntimeException
{
    private final List<List<String>> cycles;
    
    public PluginGraphCycleException(final List<List<String>> cycles) {
        this.cycles = cycles;
    }
    
    public List<List<String>> getCycles() {
        return this.cycles;
    }
}
