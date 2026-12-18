// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.command;

import java.util.function.Consumer;

public interface CommandModule extends AutoCloseable
{
    void registerCommands(final Consumer<Command> p0);
    
    default void close() {
    }
}
