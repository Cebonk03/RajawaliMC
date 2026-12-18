/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.command;

import java.util.function.Consumer;
import me.lucko.spark.paper.common.command.Command;

public interface CommandModule
extends AutoCloseable {
    public void registerCommands(Consumer<Command> var1);

    @Override
    default public void close() {
    }
}

