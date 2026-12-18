package org.eclipse.aether.named;

public interface NamedLockFactory {
   NamedLock getLock(String var1);

   void shutdown();

   default <E extends Throwable> E onFailure(E failure) {
      return failure;
   }
}
