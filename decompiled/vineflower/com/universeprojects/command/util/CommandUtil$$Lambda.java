package com.universeprojects.command.util;

import java.util.function.Supplier;
import net.kyori.adventure.text.Component;

// $VF: synthetic class
final class CommandUtil$$Lambda implements Supplier {
   private final Component arg$1;

   private CommandUtil$$Lambda(Component var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return CommandUtil.lambda$sendMessage$0(this.arg$1);
   }
}
