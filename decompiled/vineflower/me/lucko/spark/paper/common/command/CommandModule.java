package me.lucko.spark.paper.common.command;

import java.util.function.Consumer;

public interface CommandModule extends AutoCloseable {
   void registerCommands(Consumer<Command> var1);

   @Override
   default void close() {
   }
}
