package net.minecraft.commands.execution.tasks;

import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.CommandQueueEntry;
import net.minecraft.commands.execution.Frame;

// $VF: synthetic class
final class BuildContexts$$Lambda implements ContinuationTask.TaskProvider {
   private final ExecuteCommand arg$1;

   private BuildContexts$$Lambda(ExecuteCommand var1) {
      this.arg$1 = var1;
   }

   @Override
   public CommandQueueEntry create(Frame var1, Object var2) {
      return BuildContexts.lambda$execute$2(this.arg$1, var1, (ExecutionCommandSource)var2);
   }
}
