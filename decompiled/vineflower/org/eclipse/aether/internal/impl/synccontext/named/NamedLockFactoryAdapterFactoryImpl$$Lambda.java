package org.eclipse.aether.internal.impl.synccontext.named;

// $VF: synthetic class
final class NamedLockFactoryAdapterFactoryImpl$$Lambda implements Runnable {
   private final NamedLockFactoryAdapterFactoryImpl arg$1;

   private NamedLockFactoryAdapterFactoryImpl$$Lambda(NamedLockFactoryAdapterFactoryImpl var1) {
      this.arg$1 = var1;
   }

   @Override
   public void run() {
      this.arg$1.shutdown();
   }
}
