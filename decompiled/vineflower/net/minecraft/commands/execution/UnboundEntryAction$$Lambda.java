package net.minecraft.commands.execution;

// $VF: synthetic class
final class UnboundEntryAction$$Lambda implements EntryAction {
   private final UnboundEntryAction arg$1;
   private final Object arg$2;

   private UnboundEntryAction$$Lambda(UnboundEntryAction var1, Object var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void execute(ExecutionContext var1, Frame var2) {
      this.arg$1.lambda$bind$0(this.arg$2, var1, var2);
   }
}
