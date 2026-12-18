package org.jline.reader.impl;

import org.jline.terminal.Terminal;

// $VF: synthetic class
final class LineReaderImpl$$Lambda implements Terminal.SignalHandler {
   private final LineReaderImpl arg$1;

   private LineReaderImpl$$Lambda(LineReaderImpl var1) {
      this.arg$1 = var1;
   }

   @Override
   public void handle(Terminal.Signal var1) {
      this.arg$1.handleSignal(var1);
   }
}
