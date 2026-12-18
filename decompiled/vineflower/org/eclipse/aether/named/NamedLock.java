package org.eclipse.aether.named;

import java.util.concurrent.TimeUnit;

public interface NamedLock extends AutoCloseable {
   String name();

   boolean lockShared(long var1, TimeUnit var3) throws InterruptedException;

   boolean lockExclusively(long var1, TimeUnit var3) throws InterruptedException;

   void unlock();

   @Override
   void close();
}
